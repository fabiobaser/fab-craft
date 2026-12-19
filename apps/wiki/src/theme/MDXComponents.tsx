import MDXComponents from '@theme-original/MDXComponents';
import DocCardList from '@theme/DocCardList';
import GameScene from '@site/src/components/GameScene';
import Item from '@site/src/components/Item';
import RecipeFor from '@site/src/components/RecipeFor';
import ItemDetails, {ItemList} from '@site/src/components/ItemDetails';
import Since from '@site/src/components/Since';
import VersionHistory from '@site/src/components/VersionHistory';

// Components every page can use without an import.
export default {
  ...MDXComponents,
  DocCardList,
  GameScene,
  ItemDetails,
  ItemList,
  Item,
  RecipeFor,
  Since,
  VersionHistory,
};
