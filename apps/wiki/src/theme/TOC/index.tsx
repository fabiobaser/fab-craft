import React, {type ReactNode} from 'react';
import TOC from '@theme-original/TOC';
import type TOCType from '@theme/TOC';
import type {WrapperProps} from '@docusaurus/types';

type Props = WrapperProps<typeof TOCType>;

/** The table of contents of a page, with a heading. */
export default function TOCWrapper(props: Props): ReactNode {
  return (
    <div className="theme-doc-toc-desktop-wrapper">
      <p className="toc-title">On this page</p>
      <TOC {...props} />
    </div>
  );
}
