# Quest book and controller recipes

The quest book is one of Core RPG - Quests Engine, in `modpack/overrides/config/corerpg_quests/book`, the controller recipes in `data/fabcore/recipe/controller/`.

## The mod

- Fabio dislikes FTB Quests and chose Core RPG - Quests Engine (2026-12-29). The two mods cannot run together.
- All 687 quests were converted with their texts, places, dependencies, tasks and rewards. IDs are the old ones in lower case. The FTB Quests files are in Git: `git checkout 709ac73 -- modpack/overrides/config/ftbquests`. The progress in worlds was not carried over (hardly any world had some).
- Its vein mining is off (`config/corerpg_quests/server.toml`), because FTB Ultimine does the same (Fabio).
- Its book item is not given to new players, who start with the Bordarchiv only. The quest book opens with a key.
- What the mod lacks is in Fab Core (`compat/corequests`, `mixin/corequests`, `compat/emi/QuestBookEmi`): the reward `fabcore:coins`, its team stages as game stages for the Vending Machine, item tasks called like their item, clickable guide links, dependency lines from and to quest links (Fabio missed them), and EMI's keys. A link is a description line that is a JSON text component. Without the mixins, for example after an update of the mod, the book still works; the links are then shown as raw text.
- The mod's text images do not exist; the text "Platinum Line" in stage 6 is a picture (`fabcraft:textures/gui/quests/platinum_line.png`).
- **Open:** stages in a party.

## Quest book

- The group "Main Quest" has only the seven stages. The other technical chapters (Power, Ore Multiplication, Applied Energistics 2) are in the group "Tech" (Fabio).
- One chapter per stage, linear progression. A chapter opens with the gate machine of the stage before; stages 5, 6 and 7 open with the Power Regulator, the Heat Regulator and the Process Computer out of the capsules of the [Orbital Anchor](orbital-anchor.md).
- Very detailed: one quest per multiblock (tasks: the controller, then the formed machine), per intermediate product, and per building block and hatch. The technical components have no quests of their own; the guide book page Components covers them (their leftover quest texts were deleted at the user's word).
- Dependencies follow the recipes, transitively reduced. A dependency on another chapter goes through a quest link. Lines should not cross where the dependencies allow it.
- The [ore multiplication](ore-routes.md#ore-multiplication) has a chapter of its own from stage 4 to 7, like Power, because it takes machines of four stages. The quests count copper as the example (nickel for the by-products), because no installed mod connects the Smart Filter to quest tasks (looked up in the jars; the choice of Claude). It is optional: no stage depends on it. **Open:** not yet seen in game.
- Rewards are helper items and some XP, never a controller.
- The rubber of stage 2 and the Mixing Mill and Vulcanizer of stage 4 are required.
- A click on an item task or item reward of an open quest shows its recipes in EMI, a right click its uses (Fabio), and so do EMI's keys. Closing EMI goes back to the quest. The quests of the chapter map have neither.
- IDs of quests, tasks, rewards and links must be unique in the whole book.
- **Open:** texts and rewards of stages 5–7 and the chip production; the reconstructed dependencies of stages 1–4; the remaining crossings (2 in stage 4, 1 in stage 7, one line past the Motor in stage 5), which the dependencies force.

## Coins, loot bags and the Vending Machine

- The user wants loot bags (or the like) as quest rewards, and FTB Economy's shop to sell items for its coins in the game. The Vending Machine was meant for that from the start.
- The Vending Machine opens a server shop of FTB Economy instead of having a shop of its own. FTB Economy keeps shops in the world, not in the pack, so Fab Core writes the offers from data files (`data/<namespace>/vending_machine`) into the shop at every start. What is sold and for how much belongs to the modpack.
- Fab Core also makes FTB Economy's coins a reward of the quest book.
- Claude's choices, **Open** until the user has played with them:
  - Every quest pays coins on top of its old reward.
  - Shop and bags give supplies, metals and components of the player's stage, never a controller, a boss item or what a gate asks for, so that no [expedition](stages.md#expeditions-and-magic) can be bought.
  - The shop only sells. If it bought items, a farm would print coins.
  - Offers of the stages 4–7 appear with the opening quest of their chapter (stage `fabrica_stage_<n>` of the team).
  - Prices and amounts.

### Loot bags

- The bags are those of Mob Lootbags instead of the loot crates of FTB Quests (the user, 2026-12-28/29), like in GregTech: New Horizons: stage bags, and themed bags such as Magic Novice or Relic Collector.
- Weapons in bags are Forgeweave parts, not finished weapons (the user). Apotheosis gems have bags of their own, one for each stage (the user).
- Each tier is a stage: Common is 1 and 2, Mythic is 7. Four bags make one of the next tier, within the same theme.
- Claude's choices, **Open** until the user has played with them:
  - Contents, amounts and weights (`modpack/loot_bags/bags.py`), and which quest gives which bag.
  - The upgrade also costs a component of the target stage, so that bags skip no stage.
  - Creatures drop bags seldom (4%) and only the two lowest tiers; bosses drop a Relic Collector Bag half the time.
  - Gem purity goes with the stage, Cracked to Perfect. A gem may be one step better or worse.
  - The shop sells every bag except the Relic Collector Bag, magic bags included.
- The Loot Recycler stays: a good mob farm may make bags (the user, 2026-12-29). It makes only Common bags; each step up still costs a component of that stage. Claude's choice, **Open**: wheat seeds give no points.
- A Trash Bag full of junk (the user, 2026-12-29, after GTNH, where the trash pool is mixed into every bag). Claude's choice, **Open**: here it is a bag of its own, so that the other bags stay worth opening. It comes from night creatures (6%, also from spawners), three quests and the shop (15 coins), and cannot be upgraded.
- Prospector (ores), Mechanic (Create and Aeronautics) and Builder (decoration) bags (the user agreed, 2026-12-29). There is no bag for chemistry or reactors, because it would skip steps of the factory. Claude's choices, **Open**: which quest gives which, prices (Builder 40, Basic 100, Expert 260 to 280), and that the Prospector Expert Bag has no raw titanium or platinum, whose stages come later.
- An Explorer Bag (supplies for a trip away from the factory), and themed bags on more quests where they fit (the user, 2026-12-29). Claude's choices, **Open**: contents, price (80), one tier only, and the quests, 60 in all chapters except the first two stages. The three expedition bosses of the Anchor and the last one give a Monster Hunter Expert Bag, because the bosses themselves already drop relics.
- **Open:** textures and tooltips have not been seen in the game.

## Survey

- Exposure (cameras and film) is in the pack, with an optional chapter Survey in the side chapters: the player photographs places and creatures for the archive (the user's idea, 2026-12-27: quests to photograph structures). No stage depends on it.
- Each picture is an advancement without a display in `modpack/overrides/kubejs/data/fabcraft/advancement/survey/`, with Exposure's trigger `exposure:frame_exposed`. It fires when the shutter closes, so film need not be developed. The fields are `location_in_frame` and `entities_in_frame` (the mod's wiki writes `entity_in_frame`, which is wrong: the unknown field is ignored and every picture would count).
- Exposure looks at five points of the picture, up to 100 blocks away, and asks which structure they lie in.
- Claude's choices, **Open** until the user has played it: the list of places (mostly those of the [expeditions](stages.md#expeditions-and-magic)) and creatures, coins and bags, and that Exposure keeps its own recipes, which need iron.
- **Open:** the camera with shaders, and the chapter in the game.

## Chapters for the larger mods

Fabio's choices (2026-12-29):

- Cult of Azazel, Wrath of Paimon, Holyhell and Remnants: Roguelite Dungeons have no chapters. They are branches of The Hunt.
- Farmer's Delight and Spice of Life: Onion share the chapter Cooking.
- RFTools and Tempad belong to the wider chapter Getting Around, about every way to travel.
- Draconic Evolution has its own chapter in the group "Tech".
- Create with Aeronautics is one large chapter and completely optional.
- Apotheosis has its own chapter. Gateways to Eternity is a branch of The Hunt.
- `/home` and `/rtp` of FTB Essentials are off (`config/ftbessentials.snbt`), because they undercut Getting Around. `/back`, `/spawn`, `/tpa` and `/warp` stay on.

Claude's choices, **Open** until the user has played them:

- The new branches of The Hunt are on the left. "List Complete" does not need them, so no gate and no talisman waits for them.
- Paimon counts whether he is killed or spared. The kill comes from `kubejs/server_scripts/hunt.js`, because his death scene is longer than the time in which the game remembers who hit him. Riftglass needs his death, so its quest is optional.
- Cooking counts dishes the way Onion does: 1, 4, 8 and 14 different dishes for 3, 12, 24 and 42 points.
- The doors to elsewhere follow the stages their recipes have (see `rftools.js`, `tempad.js`).
- Draconic Evolution says in its first quest that the generator and the reactor are missing. The stabilized spawner has no recipe and no quest.
- Apotheosis is optional and stands in the group "Side Chapters", after The Hunt. The middle line is the World Tiers, above it gems, below it enchanting and spawners. The Summit waits for the pack's Wither quest, the Pinnacle for the Ender Dragon.
- The tier limits enchanting (level 30, 45, 60, 75, 100), so the quests from level 60 on name the tier they need.
- The four tiered gates and the endless gate of Apotheosis are in The Hunt with the other gates, and wait for the matching World Tier quest. "List Complete" does not need any gate.
- Create uses the advancements of Create, Aeronautics, Simulated, Gadgets & Gizmos, Let it Walk and Loconautics. Rock & Stone is left out, because the pack has its own ore veins.

## Fargo's Talismans

- One chapter in the group Magic with every talisman of the mod: the bases, 57 talismans, 8 Forces, 4 Souls. It ends with the Soul of Dimensions, which is required (the user, 2026-12-29): the phase Landing of the Orbital Anchor asks to see one and does not use it up, so one for each Anchor is enough, see [stages.md](stages.md).
- Optional are the guide book and the six talismans that no Force needs: Copper, Pickaxe, Apple, Mooshroom, Obsidian and Nether Star. The Nether Star Talisman makes its wearer take 50% more damage while falling, so its quest warns.
- Forgeweave's recipe script replaces vanilla gear in the recipes of the mod with its material. The texts name the replaced parts.
- The recipes are free for Claude to change (the user, 2026-12-29); they are in KubeJS `talismans.js`. All of the following is Claude's choice, accepted by the user on 2026-12-29, the required bosses included; not yet played:
  - A base takes one base of the tier before it instead of two, and the parts of its stage: Normal 3, Advanced 4, Epic 5, Legendary 6, Ultimate 7, Godly Quantum Circuits. One totem makes two Normal Bases.
  - Legendary, Ultimate and Godly Base, five Forces and the halves of the Souls take material of bosses. All eight bosses of Cataclysm are needed, of the Twilight Forest the Naga, the Lich, the Alpha Yeti, the Ur-Ghast and the goblin knights, and one boss of the Eclipsed Realm besides the one for the Landing.
  - The 24 trinkets of the dungeon can be made in stage 7, so luck is only a shortcut. So can the elytra, because the wings need 14.
  - What only chests give (enchanted golden apples) is gone, nether stars, dragon eggs and elytras are fewer. The Architect Talisman (64 blocks of reach) waits for the Robot Arm of stage 6.
  - One Soul of Dimensions, with every trinket and elytra counted as one: 37 totems (before 281), 138 Abominable Energy (458), 1 dragon egg (5), 9 nether stars, two of them in beacons (18), 15 elytras (19), 2 netherite ingots (131 blocks); 132 Riveted Iron, 196 Steel, 132 Aluminium and 56 Titanium Casings, 49 Gearboxes, 98 Magnetic Steel Rods, 33 Motors, 66 Analog, 20 Electronic, 10 Advanced Digital and 4 Quantum Circuits, 24 Carbon Composites, 11 Lightweight Frames.
  - The Talisman Pedestal has no recipe: with an Emerald Talisman it ripened a field within seconds, and the mod's config does not switch that off.
  - Iron Golem and Pickaxe Talisman double their value instead of tripling it (`config/fargostalismans-server.toml`, 1.0 instead of 2.0).
- Checked on a dedicated server: the book and the recipes load, no recipe has an empty ingredient, no circle leads back to a talisman. Not yet seen in game: the chapter itself.

## Advancements

Fabio wants advancements, because they steer the quests better than items do. What no item shows (a formed machine, a phase of the Orbital Anchor, the landing) is an advancement of Fab Core (`data/fabcore/advancement`), and the quest has an advancement task. How it is done is Claude's choice:

- A machine does not know its builder, so players near it count. It is looked at once a second, not only when it forms: so machines of existing worlds count as soon as their owner is near.
- The controller stays a task beside the formed machine, for EMI's recipe keys. Only the Orbital Anchor's quest has the controller alone, because its reward is building material; the quest Signal needs it formed.
- An old checkmark task keeps its ID when it becomes an advancement task, so nothing finished opens again.
- Ordinary machines show no message of their own, because the quest book already shows one. Gate machines and the Anchor do.
- Mekanism's reactors and turbine still count by their item.
- **Open:** whether the landing also gives an item.
- **Open:** the advancement tab and the changed quests are not yet seen in the modpack.

## Controller recipes

- Only materials of the machine's stage or an earlier one, and only components that come before it in the quest order. Gate machines cost a bit more. Nothing before the Hammer Mill needs iron.
- Boiler and Blowing Engine take Raw Rubber as seals. Every electric controller takes two Insulated Copper Wire, except the Cable Coater, which makes it. The controllers of stages 4–6 take the components of their stage, with the Gearbox in stage 5. From the Assembler on every controller takes circuits of its stage, later machines more of them, because the pack is meant to eat material; the machines before it cannot, since the Analog Circuit needs aluminium.
- Nether quartz for the Redstone Control Module in stage 4 is accepted.
- **Open:** patterns and choice of parts of stages 4–6; the number of circuits.
- **Open (for the modpack):** a plain furnace still smelts raw iron, and Create, Mekanism and FTB Materials have own ways to iron ingots, which skip the Bloomery chain.

## Power

- Power has three stages: electricity from steam (the Jumbo Dynamo, see [stages.md](stages.md#the-steam-stage-4)), then MDG as the big midgame from stage 5 to 7, then the Fusion Reactor of Mekanism Generators as a variation for the endgame. Quest book and guide cover it, with MDG's oil refinery line. Order and gating (KubeJS `power.js`: bigger machines need components of later stages) are Claude's proposal, accepted by the user.
- Flux Networks (wireless power) belongs to the endgame, about where the Fission Reactor is (the user, 2026-12-26). KubeJS `power.js` gates its Flux Core, which every plug, point, controller and storage needs: one Quantum Circuit and four Fission Reactor Casings make four. The recipe is Claude's choice.
- MDG has no event for its formed machines, so its advancement comes when a player forms or right-clicks one. One that stood before 0.33.0 needs that click.
- **Open (Claude's proposals, not answered yet):** Mekanism's Heat Generator moves behind stage 5; the Fission Reactor is needed only for the polonium of the Fusion Reactor; MDG's steam turbine gets parts of stage 7; Powah stays out.
- **Open:** the V12 differs from the Inline-6 only in the quest book (same blocks). MDG's further refinery units are not in the quest book. The quests of the gated machines do not depend on Turbine Blades or Lightweight Frames.
- Not yet seen in game: the chapter Power and the changed recipes.
