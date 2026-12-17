import React, {useEffect, useRef, useState} from 'react';
import clsx from 'clsx';
import Link from '@docusaurus/Link';
import {useLocation} from '@docusaurus/router';
import useBaseUrl from '@docusaurus/useBaseUrl';
import {useModData, type ModInfo} from '@site/src/lib/modData';
import styles from './ModSwitcher.module.css';

/** The mod whose docs are open, from the first part of the URL path. */
export function useActiveMod(): ModInfo | undefined {
  const {mods} = useModData();
  const {pathname} = useLocation();
  const base = useBaseUrl('/');
  const rest = pathname.startsWith(base) ? pathname.slice(base.length) : pathname;
  return mods.find((m) => m.id === rest.split('/')[0]);
}

export function ModIcon({mod, size = 20}: {mod: ModInfo; size?: number}) {
  return mod.icon ? (
    <img className={styles.icon} src={mod.icon} alt="" width={size} height={size} />
  ) : (
    <span className={styles.iconFallback} style={{width: size, height: size}}>
      {mod.name.replace(/^Fab /, '').charAt(0)}
    </span>
  );
}

function ModEntry({mod}: {mod: ModInfo}) {
  return (
    <span className={styles.entry}>
      <ModIcon mod={mod} size={28} />
      <span>
        <span className={styles.entryName}>
          {mod.name} <span className={styles.version}>v{mod.version}</span>
        </span>
        <span className={styles.entryDescription}>{mod.description}</span>
      </span>
    </span>
  );
}

/** Navbar item to choose the mod: a dropdown on wide screens, a list in the mobile menu. */
export default function ModSwitcher({mobile}: {mobile?: boolean}) {
  const {mods} = useModData();
  const active = useActiveMod();
  const [open, setOpen] = useState(false);
  const ref = useRef<HTMLDivElement>(null);
  const {pathname} = useLocation();

  useEffect(() => setOpen(false), [pathname]);
  useEffect(() => {
    if (!open) return;
    const close = (e: MouseEvent) => {
      if (!ref.current?.contains(e.target as Node)) setOpen(false);
    };
    document.addEventListener('mousedown', close);
    return () => document.removeEventListener('mousedown', close);
  }, [open]);

  if (mobile) {
    return (
      <li className="menu__list-item">
        <span className={styles.mobileLabel}>Mod</span>
        <ul className="menu__list">
          {mods.map((mod) => (
            <li key={mod.id} className="menu__list-item">
              <Link
                className={clsx('menu__link', mod.id === active?.id && 'menu__link--active')}
                to={`/${mod.id}/`}>
                <ModIcon mod={mod} /> <span className={styles.mobileName}>{mod.name}</span>
                <span className={styles.version}>v{mod.version}</span>
              </Link>
            </li>
          ))}
        </ul>
      </li>
    );
  }

  return (
    <div ref={ref} className={clsx('navbar__item', styles.switcher)}>
      <button
        type="button"
        className={styles.button}
        aria-haspopup="menu"
        aria-expanded={open}
        onClick={() => setOpen(!open)}>
        {active ? <ModIcon mod={active} /> : null}
        <span className={styles.buttonName}>{active ? active.name : 'Choose a mod'}</span>
        {active ? <span className={styles.version}>v{active.version}</span> : null}
        <span className={styles.caret} aria-hidden>
          ▾
        </span>
      </button>
      {open ? (
        <ul className={styles.menu} role="menu">
          {mods.map((mod) => (
            <li key={mod.id} role="none">
              <Link
                role="menuitem"
                className={clsx(styles.menuItem, mod.id === active?.id && styles.menuItemActive)}
                to={`/${mod.id}/`}>
                <ModEntry mod={mod} />
              </Link>
            </li>
          ))}
        </ul>
      ) : null}
    </div>
  );
}
