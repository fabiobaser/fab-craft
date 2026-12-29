// Written by modpack/loot_bags/generate.py: the themed loot bags in the creative tab of Mob Lootbags, where EMI finds them.

const LOOT_BAGS = [
  {"id": "mob_loot_bags:uncommonlootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "magic"}}, "minecraft:custom_model_data": 1, "minecraft:item_name": {"color": "#55c04a", "translate": "item.fabcraft.loot_bag.magic_novice"}}},
  {"id": "mob_loot_bags:rarelootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "magic"}}, "minecraft:custom_model_data": 2, "minecraft:item_name": {"color": "#4a8cff", "translate": "item.fabcraft.loot_bag.magic_adept"}}},
  {"id": "mob_loot_bags:epiclootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "magic"}}, "minecraft:custom_model_data": 3, "minecraft:item_name": {"color": "#b45cff", "translate": "item.fabcraft.loot_bag.magic_master"}}},
  {"id": "mob_loot_bags:epiclootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "relics"}}, "minecraft:custom_model_data": 4, "minecraft:item_name": {"color": "#b45cff", "translate": "item.fabcraft.loot_bag.relic_collector"}}},
  {"id": "mob_loot_bags:uncommonlootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "monster_hunter"}}, "minecraft:custom_model_data": 5, "minecraft:item_name": {"color": "#55c04a", "translate": "item.fabcraft.loot_bag.monster_hunter_basic"}}},
  {"id": "mob_loot_bags:epiclootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "monster_hunter"}}, "minecraft:custom_model_data": 6, "minecraft:item_name": {"color": "#b45cff", "translate": "item.fabcraft.loot_bag.monster_hunter_expert"}}},
  {"id": "mob_loot_bags:commonlootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "farmer"}}, "minecraft:custom_model_data": 7, "minecraft:item_name": {"color": "#b9a98c", "translate": "item.fabcraft.loot_bag.farmer_basic"}}},
  {"id": "mob_loot_bags:rarelootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "farmer"}}, "minecraft:custom_model_data": 8, "minecraft:item_name": {"color": "#4a8cff", "translate": "item.fabcraft.loot_bag.farmer_expert"}}},
  {"id": "mob_loot_bags:uncommonlootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "rancher"}}, "minecraft:custom_model_data": 9, "minecraft:item_name": {"color": "#55c04a", "translate": "item.fabcraft.loot_bag.rancher_basic"}}},
  {"id": "mob_loot_bags:rarelootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "rancher"}}, "minecraft:custom_model_data": 10, "minecraft:item_name": {"color": "#4a8cff", "translate": "item.fabcraft.loot_bag.rancher_expert"}}},
  {"id": "mob_loot_bags:uncommonlootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "gourmet"}}, "minecraft:custom_model_data": 11, "minecraft:item_name": {"color": "#55c04a", "translate": "item.fabcraft.loot_bag.gourmet"}}},
  {"id": "mob_loot_bags:rarelootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "network"}}, "minecraft:custom_model_data": 12, "minecraft:item_name": {"color": "#4a8cff", "translate": "item.fabcraft.loot_bag.network_basic"}}},
  {"id": "mob_loot_bags:legendarylootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "network"}}, "minecraft:custom_model_data": 13, "minecraft:item_name": {"color": "#ffb627", "translate": "item.fabcraft.loot_bag.network_expert"}}},
  {"id": "mob_loot_bags:commonlootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "gems"}}, "minecraft:custom_model_data": 20, "minecraft:item_name": {"color": "#b9a98c", "translate": "item.fabcraft.loot_bag.gems_cracked"}}},
  {"id": "mob_loot_bags:uncommonlootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "gems"}}, "minecraft:custom_model_data": 21, "minecraft:item_name": {"color": "#55c04a", "translate": "item.fabcraft.loot_bag.gems_chipped"}}},
  {"id": "mob_loot_bags:rarelootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "gems"}}, "minecraft:custom_model_data": 22, "minecraft:item_name": {"color": "#4a8cff", "translate": "item.fabcraft.loot_bag.gems_flawed"}}},
  {"id": "mob_loot_bags:epiclootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "gems"}}, "minecraft:custom_model_data": 23, "minecraft:item_name": {"color": "#b45cff", "translate": "item.fabcraft.loot_bag.gems_normal"}}},
  {"id": "mob_loot_bags:legendarylootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "gems"}}, "minecraft:custom_model_data": 24, "minecraft:item_name": {"color": "#ffb627", "translate": "item.fabcraft.loot_bag.gems_flawless"}}},
  {"id": "mob_loot_bags:mythiclootbag", "count": 1, "components": {"minecraft:custom_data": {"mob_loot_bags": {"theme": "gems"}}, "minecraft:custom_model_data": 25, "minecraft:item_name": {"color": "#ff4f8b", "translate": "item.fabcraft.loot_bag.gems_perfect"}}}
]

StartupEvents.modifyCreativeTab('mob_loot_bags:loot_bags_creative_tab', event => {
  event.add(LOOT_BAGS.map(bag => Item.of(bag.id, bag.count, bag.components)))
})
