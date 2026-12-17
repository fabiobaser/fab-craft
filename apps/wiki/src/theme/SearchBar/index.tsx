import React, {Fragment, useCallback, useEffect, useMemo, useRef, useState, type ReactNode} from 'react';
import {createPortal} from 'react-dom';
import clsx from 'clsx';
import {useHistory} from '@docusaurus/router';
import useBaseUrl from '@docusaurus/useBaseUrl';
import type MiniSearch from 'minisearch';
import {useActiveMod} from '@site/src/components/ModSwitcher';
import {excerpt, loadIndex, search, type SearchDoc, type SearchHit} from '@site/src/lib/search';
import styles from './styles.module.css';

function SearchIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden>
      <circle cx="11" cy="11" r="7" />
      <path d="m20 20-3.5-3.5" />
    </svg>
  );
}

/** The text with the search terms marked. */
function Highlight({text, terms}: {text: string; terms: string[]}): ReactNode {
  if (terms.length === 0) return text;
  const escaped = terms.map((t) => t.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')).sort((a, b) => b.length - a.length);
  const parts = text.split(new RegExp(`(${escaped.join('|')})`, 'gi'));
  return parts.map((part, i) => (i % 2 === 1 ? <mark key={i}>{part}</mark> : <Fragment key={i}>{part}</Fragment>));
}

function isMac(): boolean {
  return typeof navigator !== 'undefined' && /Mac|iPhone|iPad/.test(navigator.platform);
}

/**
 * Full-text search over all mods: a button in the navbar and a dialog that opens with it, Ctrl K (⌘ K) or /. The
 * index (search-index.json, made by plugins/mod-data.ts) loads when the dialog opens for the first time.
 */
export default function SearchBar(): ReactNode {
  const [open, setOpen] = useState(false);
  const [mac, setMac] = useState(false);

  useEffect(() => {
    setMac(isMac());
    const onKey = (e: KeyboardEvent) => {
      const target = e.target as HTMLElement | null;
      const typing = !!target && (target.isContentEditable || /^(INPUT|TEXTAREA|SELECT)$/.test(target.tagName));
      if ((e.key === 'k' || e.key === 'K') && (e.ctrlKey || e.metaKey)) {
        e.preventDefault();
        setOpen((o) => !o);
      } else if (e.key === '/' && !typing) {
        e.preventDefault();
        setOpen(true);
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, []);

  return (
    <>
      <button type="button" className={styles.button} onClick={() => setOpen(true)} aria-label="Search">
        <SearchIcon />
        <span className={styles.buttonLabel}>Search</span>
        <kbd className={styles.kbd}>{mac ? '⌘ K' : 'Ctrl K'}</kbd>
      </button>
      {open ? createPortal(<SearchDialog onClose={() => setOpen(false)} />, document.body) : null}
    </>
  );
}

function SearchDialog({onClose}: {onClose: () => void}) {
  const indexUrl = useBaseUrl('/search-index.json');
  const history = useHistory();
  const activeMod = useActiveMod();
  const [miniSearch, setMiniSearch] = useState<MiniSearch<SearchDoc>>();
  const [error, setError] = useState<string>();
  const [query, setQuery] = useState('');
  const [selected, setSelected] = useState(0);
  const inputRef = useRef<HTMLInputElement>(null);
  const listRef = useRef<HTMLUListElement>(null);

  useEffect(() => {
    loadIndex(indexUrl).then(setMiniSearch, (e: Error) => setError(e.message));
    inputRef.current?.focus();
    const overflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    return () => {
      document.body.style.overflow = overflow;
    };
  }, [indexUrl]);

  const hits: SearchHit[] = useMemo(
    () => (miniSearch && query.trim() ? search(miniSearch, query.trim(), activeMod?.id) : []),
    [miniSearch, query, activeMod?.id],
  );

  useEffect(() => setSelected(0), [query]);
  useEffect(() => {
    listRef.current?.querySelector<HTMLElement>(`[data-index="${selected}"]`)?.scrollIntoView({block: 'nearest'});
  }, [selected]);

  const go = useCallback(
    (hit: SearchHit | undefined) => {
      if (!hit) return;
      onClose();
      history.push(hit.permalink);
    },
    [history, onClose],
  );

  const onKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Escape') {
      e.preventDefault();
      onClose();
    } else if (e.key === 'ArrowDown') {
      e.preventDefault();
      setSelected((s) => Math.min(s + 1, hits.length - 1));
    } else if (e.key === 'ArrowUp') {
      e.preventDefault();
      setSelected((s) => Math.max(s - 1, 0));
    } else if (e.key === 'Enter') {
      e.preventDefault();
      go(hits[selected]);
    }
  };

  return (
    <div className={styles.backdrop} onMouseDown={onClose}>
      <div
        className={styles.dialog}
        role="dialog"
        aria-modal="true"
        aria-label="Search the wiki"
        onMouseDown={(e) => e.stopPropagation()}
        onKeyDown={onKeyDown}>
        <div className={styles.inputRow}>
          <SearchIcon />
          <input
            ref={inputRef}
            className={styles.input}
            placeholder={activeMod ? `Search ${activeMod.name} and the other mods` : 'Search all mods'}
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            role="combobox"
            aria-expanded={hits.length > 0}
            aria-controls="wiki-search-results"
            aria-activedescendant={hits[selected] ? `wiki-search-${selected}` : undefined}
            spellCheck={false}
            autoComplete="off"
          />
          <kbd className={styles.kbd} onClick={onClose}>
            Esc
          </kbd>
        </div>
        <div className={styles.body}>
          {error ? <p className={styles.message}>The search index could not be loaded: {error}</p> : null}
          {!error && !miniSearch ? <p className={styles.message}>Loading…</p> : null}
          {miniSearch && !query.trim() ? (
            <p className={styles.message}>Search pages, machines, items and mechanics of all mods.</p>
          ) : null}
          {miniSearch && query.trim() && hits.length === 0 ? (
            <p className={styles.message}>No results for “{query.trim()}”.</p>
          ) : null}
          {hits.length > 0 ? (
            <ul ref={listRef} id="wiki-search-results" className={styles.results} role="listbox">
              {hits.map((hit, i) => (
                <li
                  key={hit.id}
                  id={`wiki-search-${i}`}
                  data-index={i}
                  role="option"
                  aria-selected={i === selected}
                  className={clsx(styles.result, i === selected && styles.resultSelected)}
                  onMouseMove={() => setSelected(i)}
                  onClick={() => go(hit)}>
                  <span className={styles.path}>
                    {hit.section ? `${hit.modName} › ${hit.page}` : hit.modName}
                  </span>
                  <span className={styles.title}>
                    <Highlight text={hit.section ?? hit.page} terms={hit.terms} />
                  </span>
                  {hit.text ? (
                    <span className={styles.excerpt}>
                      <Highlight text={excerpt(hit.text, hit.terms)} terms={hit.terms} />
                    </span>
                  ) : null}
                </li>
              ))}
            </ul>
          ) : null}
        </div>
        <div className={styles.footer}>
          <span>
            <kbd className={styles.kbd}>↑</kbd> <kbd className={styles.kbd}>↓</kbd> to choose
          </span>
          <span>
            <kbd className={styles.kbd}>Enter</kbd> to open
          </span>
          <span>
            <kbd className={styles.kbd}>Esc</kbd> to close
          </span>
        </div>
      </div>
    </div>
  );
}
