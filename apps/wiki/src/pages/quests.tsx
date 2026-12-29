import React, {type ReactNode} from 'react';
import Layout from '@theme/Layout';
import QuestBookViewer from '@site/src/components/QuestBook';

/** The quest book of the modpack, read from modpack/overrides/config/corerpg_quests/book. */
export default function QuestsPage(): ReactNode {
  return (
    <Layout title="Quest Book" description="The quest book of the modpack: chapters, quests, tasks and rewards" noFooter>
      <QuestBookViewer />
    </Layout>
  );
}
