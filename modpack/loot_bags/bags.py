"""What the loot bags hold. generate.py turns these tables into the files of the pack; see the README, "Loot bags".

An entry is "item count weight". The count is a number or a range (2-6), the weight how often it comes compared with the
other entries of its list. "part@material,material" is a part of Forgeweave, one entry for each material.
"""

# Each tier belongs to a stage. The upgrade of four bags into one of the next tier costs a component of that stage.
TIERS = ['common', 'uncommon', 'rare', 'epic', 'legendary', 'mythic']
UPGRADE = {
    'uncommon': 'fabcore:riveted_iron_casing',
    'rare': 'fabcore:pressure_gauge',
    'epic': 'fabcore:motor',
    'legendary': 'fabcore:advanced_motor',
    'mythic': 'fabcore:digital_circuit',
}

# What a gate asks for (kubejs/server_scripts/expeditions.js and the Orbital Anchor) must be in no bag.
GATE_ITEMS = r'''breeze_rod|_trophy$|soul_stained_steel|terrasteel|^cataclysm:|ingot_void|nugget_void|plate_void|void_seed
|blood_orb_master|crypt_sigil|watchers_eye|sovereigns_sigil|gaia_ingot|nether_star|netherite'''.replace('\n', '')

# ---------------------------------------------------------------------------------------------------- stage bags
# supplies: two or three finds, with the supplies of the tier before mixed in. finds: one. highlight: rarely one more.

STAGE = {
    'common': {
        'supplies': '''
            minecraft:charcoal 8-16 10
            minecraft:coal 4-10 8
            minecraft:clay_ball 12-24 8
            minecraft:bread 4-8 8
            minecraft:baked_potato 4-8 6
            minecraft:cooked_chicken 3-6 6
            minecraft:apple 3-6 4
            minecraft:torch 12-24 8
            minecraft:arrow 8-20 6
            minecraft:string 3-8 6
            minecraft:leather 2-6 6
            minecraft:feather 4-8 4
            minecraft:flint 4-8 5
            minecraft:bone_meal 8-16 6
            minecraft:copper_ingot 4-10 7
            ftbmaterials:tin_raw_ore 4-8 6
            minecraft:glass 8-16 4
            minecraft:oak_log 8-16 5
            minecraft:paper 4-8 3
            farmersdelight:canvas 2-4 3
            farmersdelight:rope 4-8 3
            farmersdelight:onion 2-4 3
            farmersdelight:tomato 2-4 3
        ''',
        'finds': '''
            pickaxe_head@flint,copper,bronze 1 4
            shovel_head@flint,copper,bronze 1 3
            axe_head@flint,copper,bronze 1 3
            tool_handle@bone,copper 1 4
            tool_binding@copper,bronze 1 4
            sharpening_kit@flint,copper,bronze 1 3
            minecraft:slime_ball 2-4 6
            minecraft:gunpowder 3-6 5
            minecraft:iron_nugget 6-12 5
            minecraft:gold_nugget 6-12 5
            minecraft:lantern 2-4 5
            minecraft:painting 1-2 4
            minecraft:item_frame 2-4 4
            minecraft:candle 2-6 4
            minecraft:clock 1 2
            minecraft:compass 1 3
            minecraft:book 1-3 4
            minecraft:experience_bottle 2-4 6
            minecraft:cherry_sapling 1-2 3
            minecraft:bucket 1 4
            minecraft:goat_horn 1 2
            minecraft:angler_pottery_sherd 1 1
            minecraft:friend_pottery_sherd 1 1
        ''',
        'highlight': (0.08, '''
            minecraft:ender_pearl 1-2 6
            minecraft:golden_apple 1 6
            minecraft:name_tag 1 4
            minecraft:saddle 1 4
            minecraft:spyglass 1 4
            minecraft:music_disc_cat 1 2
            minecraft:music_disc_13 1 2
            artifacts:plastic_drinking_hat 1 1
            artifacts:umbrella 1 1
            artifacts:snorkel 1 1
            artifacts:whoopee_cushion 1 1
        '''),
    },
    'uncommon': {
        'supplies': '''
            minecraft:iron_ingot 4-8 10
            minecraft:raw_iron 6-12 8
            minecraft:coal 8-20 7
            minecraft:copper_ingot 8-16 6
            ftbmaterials:tin_ingot 6-12 6
            ftbmaterials:bronze_ingot 4-8 8
            ftbmaterials:lead_raw_ore 4-10 6
            ftbmaterials:zinc_raw_ore 4-10 6
            fabcore:refractory_bricks 6-12 8
            fabcore:fire_brick 6-16 5
            fabcore:quicklime 4-10 5
            fabcore:iron_bolts 3-6 7
            fabcore:raw_rubber 3-6 5
            minecraft:redstone 6-12 6
            minecraft:cooked_beef 4-8 7
            minecraft:golden_carrot 2-5 5
            farmersdelight:beef_stew 1-3 3
        ''',
        'finds': '''
            pickaxe_head@bronze,iron 1 5
            shovel_head@bronze,iron 1 3
            axe_head@bronze,iron 1 4
            hammer_head@bronze,iron 1 2
            excavator_head@bronze,iron 1 2
            tough_tool_rod@bronze,iron 1 2
            sharpening_kit@bronze,iron 1 4
            fabcore:spring 1-3 7
            fabcore:riveted_iron_casing 1-2 6
            ftbmaterials:iron_plate 2-4 6
            ftbmaterials:iron_rod 3-6 6
            minecraft:slime_ball 3-6 6
            minecraft:gold_ingot 1-3 5
            minecraft:experience_bottle 3-6 7
            minecraft:ender_pearl 1-2 5
            minecraft:tnt 1-3 3
            minecraft:hopper 1 3
            minecraft:rail 8-16 3
            minecraft:chain 4-8 3
            minecraft:amethyst_shard 3-6 4
            minecraft:prize_pottery_sherd 1 1
            minecraft:heart_pottery_sherd 1 1
            minecraft:globe_banner_pattern 1 2
        ''',
        'highlight': (0.08, '''
            minecraft:golden_apple 1-2 6
            minecraft:diamond 1 5
            forgeweave:mending_moss 1 2
            forgeweave:expander_h 1 2
            forgeweave:expander_w 1 2
            minecraft:music_disc_blocks 1 2
            minecraft:music_disc_chirp 1 2
            artifacts:pickaxe_heater 1 1
            artifacts:running_shoes 1 1
            artifacts:snowshoes 1 1
            artifacts:novelty_drinking_hat 1 1
        '''),
    },
    'rare': {
        'supplies': '''
            ftbmaterials:steel_ingot 4-8 10
            minecraft:iron_ingot 8-16 8
            ftbmaterials:coal_coke_gem 6-12 8
            fabcore:pig_iron 4-10 6
            fabcore:vulcanized_rubber 3-6 7
            fabcore:raw_rubber 6-12 5
            ftbmaterials:sulfur_dust 4-10 5
            ftbmaterials:osmium_ingot 2-5 5
            minecraft:redstone 12-24 6
            minecraft:glowstone_dust 8-16 5
            minecraft:quartz 6-12 5
            minecraft:lapis_lazuli 8-16 4
            minecraft:cooked_beef 8-12 5
            minecraft:golden_carrot 4-8 5
            farmersdelight:steak_and_potatoes 1-3 3
        ''',
        'finds': '''
            pickaxe_head@steel,cobalt 1 4
            shovel_head@steel,cobalt 1 2
            axe_head@steel,cobalt 1 3
            hammer_head@steel,cobalt 1 3
            excavator_head@steel,cobalt 1 3
            broad_axe_head@steel,cobalt 1 2
            sharpening_kit@steel,cobalt 1 3
            fabcore:steel_casing 1 6
            fabcore:pressure_gauge 1-2 6
            fabcore:pressure_valve 1-2 6
            fabcore:gasket 2-4 6
            fabcore:small_piston 1-2 6
            fabcore:gearbox 1 5
            fabcore:copper_coil 1-2 5
            fabcore:steel_beam 2-4 5
            minecraft:gold_ingot 3-6 5
            minecraft:obsidian 4-8 4
            minecraft:ender_pearl 2-4 5
            minecraft:experience_bottle 6-10 6
            minecraft:blaze_rod 1-3 4
            minecraft:sea_lantern 2-6 3
            minecraft:guster_banner_pattern 1 2
        ''',
        'highlight': (0.09, '''
            minecraft:diamond 1-2 6
            minecraft:golden_apple 2-3 5
            minecraft:totem_of_undying 1 2
            forgeweave:mending_moss 1 3
            forgeweave:silky_cloth 1 2
            minecraft:music_disc_stal 1 2
            minecraft:music_disc_wait 1 2
            artifacts:night_vision_goggles 1 1
            artifacts:cloud_in_a_bottle 1 1
            artifacts:strider_shoes 1 1
            artifacts:golden_hook 1 1
        '''),
    },
    'epic': {
        'supplies': '''
            ftbmaterials:aluminum_ingot 4-8 10
            ftbmaterials:steel_ingot 8-16 8
            fabcore:insulated_copper_wire 4-10 8
            ftbmaterials:graphite_ingot 3-6 5
            fabcore:magnesium_ingot 2-5 5
            fabcore:alumina 4-10 5
            fabcore:vulcanized_rubber 6-12 6
            ftbmaterials:coal_coke_gem 12-24 5
            minecraft:quartz 12-24 6
            minecraft:redstone 16-32 5
            minecraft:gold_ingot 4-10 5
            minecraft:golden_carrot 8-12 5
            farmersdelight:roast_chicken 1-3 3
        ''',
        'finds': '''
            pickaxe_head@cobalt,ardite 1 4
            axe_head@cobalt,ardite 1 3
            hammer_head@cobalt,ardite 1 3
            excavator_head@cobalt,ardite 1 3
            vein_hammer_head@steel,cobalt 1 3
            sharpening_kit@cobalt,ardite 1 3
            fabcore:motor 1 6
            fabcore:pump 1 4
            fabcore:conveyor_module 1 4
            fabcore:vacuum_tube 2-4 6
            fabcore:phenolic_board 2-4 6
            fabcore:aluminium_casing 1 5
            fabcore:aluminium_profile 2-4 5
            fabcore:gearbox 1-2 5
            mekanism:basic_universal_cable 4-8 4
            mekanism:basic_mechanical_pipe 4-8 4
            minecraft:diamond 1-2 5
            minecraft:ender_pearl 4-6 4
            minecraft:experience_bottle 8-14 5
            minecraft:blaze_rod 2-4 4
            minecraft:ghast_tear 1-2 3
            minecraft:shulker_shell 1 1
        ''',
        'highlight': (0.1, '''
            minecraft:totem_of_undying 1 5
            minecraft:diamond 3-5 5
            minecraft:golden_apple 3-5 4
            forgeweave:silky_jewel 1 2
            forgeweave:extra_modifier 1 2
            minecraft:music_disc_ward 1 2
            minecraft:music_disc_strad 1 2
            artifacts:digging_claws 1 1
            artifacts:lucky_scarf 1 1
            artifacts:universal_attractor 1 1
            artifacts:bunny_hoppers 1 1
        '''),
    },
    'legendary': {
        'supplies': '''
            ftbmaterials:titanium_ingot 2-5 9
            ftbmaterials:aluminum_ingot 8-16 8
            ftbmaterials:steel_ingot 16-32 7
            fabcore:insulated_copper_wire 8-20 7
            fabcore:metallurgical_silicon 3-6 6
            fabcore:titanium_sponge 2-5 5
            ftbmaterials:platinum_ingot 1-2 3
            fabcore:boron 2-4 4
            fabcore:phosphorus 2-4 4
            minecraft:quartz 24-48 5
            minecraft:redstone 32-64 5
            minecraft:golden_carrot 12-20 4
            farmersdelight:honey_glazed_ham 1-3 3
        ''',
        'finds': '''
            pickaxe_head@titanium,manyullyn 1 3
            hammer_head@titanium,manyullyn 1 3
            excavator_head@titanium,manyullyn 1 3
            vein_hammer_head@titanium,manyullyn 1 2
            sharpening_kit@titanium,manyullyn 1 2
            fabcore:titanium_casing 1 5
            fabcore:advanced_motor 1 5
            fabcore:advanced_pump 1 4
            fabcore:sensor 1 5
            fabcore:robot_arm 1 4
            fabcore:turbine_blade 1-3 5
            fabcore:capacitor 2-6 6
            fabcore:resistor 2-6 6
            fabcore:transistor 2-6 6
            fabcore:ceramic_board 1-3 5
            fabcore:conductor 1-3 5
            fabcore:motor 1-3 5
            minecraft:diamond 2-4 5
            minecraft:experience_bottle 12-20 4
            minecraft:shulker_shell 1-2 3
        ''',
        'highlight': (0.1, '''
            minecraft:enchanted_golden_apple 1 3
            minecraft:totem_of_undying 1 5
            forgeweave:extra_modifier 1 3
            minecraft:sponge 2-4 3
            minecraft:music_disc_otherside 1 2
            minecraft:music_disc_pigstep 1 2
            artifacts:helium_flamingo 1 1
            artifacts:power_glove 1 1
            artifacts:cross_necklace 1 1
            artifacts:crystal_heart 1 1
        '''),
    },
    'mythic': {
        'supplies': '''
            ftbmaterials:titanium_ingot 6-14 9
            ftbmaterials:platinum_ingot 1-4 5
            ftbmaterials:aluminum_ingot 16-32 7
            fabcore:carbon_fibre 3-8 7
            fabcore:polysilicon 2-5 6
            fabcore:insulated_copper_wire 16-32 6
            fabcore:metallurgical_silicon 6-12 5
            fabcore:magnesium_ingot 6-12 4
            minecraft:diamond 2-5 4
            minecraft:golden_carrot 16-32 4
            farmersdelight:shepherds_pie 1-3 3
        ''',
        'finds': '''
            hammer_head@manyullyn 1 2
            excavator_head@manyullyn 1 2
            vein_hammer_head@manyullyn 1 2
            fabcore:carbon_composite 1-3 6
            fabcore:epoxy_board 1-3 6
            fabcore:silicon_wafer 1-3 6
            fabcore:lead_frame 2-4 5
            fabcore:lightweight_frame 1 4
            fabcore:digital_circuit 1 4
            fabcore:memory_chip 1-2 4
            fabcore:logic_gates 1-2 4
            fabcore:large_advanced_motor 1 3
            fabcore:large_advanced_pump 1 3
            fabcore:rotor_blade 1-2 4
            fabcore:titanium_casing 1-2 5
            fabcore:advanced_motor 1-2 5
            fabcore:robot_arm 1-2 4
            fabcore:field_emitter 1 2
            minecraft:shulker_shell 2-4 3
        ''',
        'highlight': (0.12, '''
            minecraft:enchanted_golden_apple 1-2 5
            minecraft:totem_of_undying 1-2 5
            forgeweave:extra_modifier 1 4
            minecraft:heart_of_the_sea 1 2
            minecraft:sniffer_egg 1 2
            minecraft:music_disc_creator 1 2
            minecraft:music_disc_relic 1 2
            artifacts:chorus_totem 1 1
            artifacts:warp_drive 1 1
            artifacts:scarf_of_invisibility 1 1
        '''),
    },
}

# ---------------------------------------------------------------------------------------------------- themed bags
# name: tier, theme (the word in the tooltip and the name of its loot table), title, model number, body colour, emblem,
# and its pools: (rolls, chance, entries). upgrade: the bag that four of the bag before make.

ALL_CRYSTALS = '''
    thaumaturge:crystal_aer 1-3 3
    thaumaturge:crystal_aqua 1-3 3
    thaumaturge:crystal_ignis 1-3 3
    thaumaturge:crystal_terra 1-3 3
    thaumaturge:crystal_ordo 1-3 3
    thaumaturge:crystal_perditio 1-3 3
'''

THEMED = {
    'magic_novice': dict(
        tier='uncommon', theme='magic', title='Magic Novice Bag', model=1, body='#7a4bd0', emblem='star', pools=[
            ('2-3', 1, '''
                botania:mana_powder 3-6 6
                botania:livingrock 8-16 4
                botania:livingwood_log 4-8 4
                botania:manasteel_ingot 1-3 5
                botania:mana_string 2-4 4
                botania:fertilizer 2-4 4
                malum:hex_ash 3-6 6
                malum:arcane_charcoal 4-8 4
                malum:sacred_spirit 2-5 4
                malum:wicked_spirit 2-5 4
                malum:earthen_spirit 2-5 3
                malum:aerial_spirit 2-5 3
                malum:runewood_log 4-8 3
                neovitae:rune_blank 1-2 5
                neovitae:reagent_water 1 3
                neovitae:reagent_lava 1 3
                neovitae:melee_anointment 1 3
                neovitae:quick_draw_anointment 1 3
                thaumaturge:salis_mundus 1-3 5
                thaumaturge:amber 2-4 5
                thaumaturge:quicksilver 2-4 5
                thaumaturge:nugget_quartz 4-8 3
                ars_nouveau:source_gem 3-8 6
                ars_nouveau:magebloom_fiber 2-4 4
                ars_nouveau:blank_parchment 2-4 4
                ars_nouveau:air_essence 1-2 3
                ars_nouveau:fire_essence 1-2 3
                ars_nouveau:sourceberry_bush 2-6 3
                minecraft:experience_bottle 3-6 5
            ''' + ALL_CRYSTALS),
            (1, 0.35, '''
                botania:rune_water 1 4
                botania:rune_fire 1 4
                botania:rune_earth 1 4
                botania:rune_air 1 4
                botania:mana_pearl 1 4
                botania:mana_diamond 1 3
                malum:refined_soulstone 2-4 5
                thaumaturge:curio_knowledge 1 3
                thaumaturge:curio_arcane 1 3
                thaumaturge:focus_1 1 2
                ars_nouveau:ring_of_potential 1 2
                ars_nouveau:dull_trinket 1 2
                ars_nouveau:warp_scroll 1 3
                ars_nouveau:starbuncle_shards 1 2
                botania:cosmetic_witch_pin 1 1
                botania:cosmetic_tiny_potato_mask 1 1
            '''),
        ]),
    'magic_adept': dict(
        tier='rare', theme='magic', title='Magic Adept Bag', model=2, body='#7a4bd0', emblem='star', upgrade='magic_novice',
        pools=[
            ('2-3', 1, '''
                botania:manasteel_ingot 3-6 6
                botania:mana_pearl 1-3 5
                botania:mana_diamond 1-3 5
                botania:mana_quartz 4-8 3
                botania:pixie_dust 1-3 3
                botania:rune_mana 1 4
                botania:rune_spring 1 3
                botania:rune_summer 1 3
                botania:rune_autumn 1 3
                botania:rune_winter 1 3
                malum:refined_soulstone 4-8 6
                malum:refined_brilliance 2-5 4
                malum:hallowed_gold_ingot 1-3 5
                malum:arcane_spirit 3-6 4
                malum:eldritch_spirit 1-3 3
                malum:infernal_spirit 3-6 4
                malum:blazing_quartz 2-5 3
                neovitae:rune_speed 1 4
                neovitae:rune_capacity 1 4
                neovitae:rune_sacrifice 1 3
                neovitae:rune_sacrifice_self 1 3
                neovitae:reagent_binding 1 3
                neovitae:reagent_sight 1 3
                neovitae:looting_anointment 1 3
                neovitae:fortune_anointment 1 3
                thaumaturge:ingot_thaumium 2-5 6
                thaumaturge:ingot_brass 3-6 4
                thaumaturge:fabric 2-4 4
                thaumaturge:salis_mundus 3-6 4
                thaumaturge:mechanism_simple 1-2 4
                ars_nouveau:source_gem 8-16 5
                ars_nouveau:conjuration_essence 1-2 4
                ars_nouveau:abjuration_essence 1-2 4
                ars_nouveau:manipulation_essence 1-2 4
                ars_nouveau:blank_thread 1-2 3
                minecraft:experience_bottle 6-10 4
            '''),
            (1, 0.35, '''
                botania:elementium_ingot 1-2 4
                botania:mana_ring 1 2
                botania:aura_ring 1 2
                botania:lens_speed 1 3
                botania:lens_power 1 3
                malum:rune_of_dexterity 1 2
                malum:rune_of_reinforcement 1 2
                malum:gilded_ring 1 3
                malum:ornate_necklace 1 3
                thaumaturge:curio_ancient 1 3
                thaumaturge:curio_twisted 1 3
                thaumaturge:focus_2 1 2
                thaumaturge:amulet_vis 1 2
                ars_nouveau:ring_of_lesser_discount 1 2
                ars_nouveau:amulet_of_mana_regen 1 2
                ars_nouveau:thread_feather 1 2
                ars_nouveau:thread_heights 1 2
                ars_nouveau:stable_warp_scroll 1 2
                neovitae:lava_crystal 1 2
            '''),
        ]),
    'magic_master': dict(
        tier='epic', theme='magic', title='Magic Master Bag', model=3, body='#7a4bd0', emblem='star', upgrade='magic_adept',
        pools=[
            ('2-3', 1, '''
                botania:elementium_ingot 3-6 6
                botania:dragonstone 1-3 5
                botania:pixie_dust 3-6 4
                botania:life_essence 1-3 4
                botania:rune_lust 1 2
                botania:rune_gluttony 1 2
                botania:rune_greed 1 2
                botania:rune_sloth 1 2
                botania:rune_wrath 1 2
                botania:rune_envy 1 2
                botania:rune_pride 1 2
                malum:hallowed_gold_ingot 4-8 5
                malum:malignant_lead 1-3 4
                malum:null_slate 1-3 4
                malum:mnemonic_fragment 1-3 4
                malum:auric_embers 1-3 4
                malum:umbral_spirit 1-2 3
                neovitae:rune_2_speed 1 3
                neovitae:rune_2_capacity 1 3
                neovitae:rune_acceleration 1 4
                neovitae:rune_orb 1 3
                neovitae:raw_demonite 1-3 4
                neovitae:hellforged_dust 1-3 4
                thaumaturge:ingot_thaumium 6-12 5
                thaumaturge:mechanism_complex 1-2 4
                thaumaturge:morphic_resonator 1-2 4
                thaumaturge:curio_eldritch 1-2 4
                thaumaturge:eldritch_eye 1 2
                ars_nouveau:source_gem_block 3-6 4
                ars_nouveau:wilden_horn 1-2 3
                ars_nouveau:wilden_wing 1-2 3
                ars_nouveau:wilden_spike 1-2 3
                minecraft:experience_bottle 12-20 4
            '''),
            (1, 0.35, '''
                botania:mana_ring_greater 1 2
                botania:aura_ring_greater 1 2
                botania:cloud_pendant 1 2
                botania:cosmetic_devil_horns 1 1
                botania:cosmetic_wicked_eyepatch 1 1
                malum:rune_of_culling 1 2
                malum:rune_of_heresy 1 2
                malum:rune_of_spell_mastery 1 2
                malum:ring_of_curative_talent 1 2
                malum:ring_of_manaweaving 1 2
                thaumaturge:focus_3 1 2
                thaumaturge:cloud_ring 1 2
                thaumaturge:curiosity_band 1 2
                ars_nouveau:ring_of_greater_discount 1 2
                ars_nouveau:thread_spellpower 1 2
                ars_nouveau:thread_undying 1 1
                ars_nouveau:enchanters_mirror 1 2
                neovitae:fortune_anointment_3 1 2
                neovitae:looting_anointment_3 1 2
            '''),
        ]),
    'relic_collector': dict(
        tier='epic', theme='relics', title='Relic Collector Bag', model=4, body='#b8863a', emblem='eye', pools=[
            (1, 1, '''
                artifacts:anglers_hat 1 4
                artifacts:antidote_vessel 1 4
                artifacts:aqua_dashers 1 3
                artifacts:bunny_hoppers 1 4
                artifacts:charm_of_shrinking 1 3
                artifacts:charm_of_sinking 1 4
                artifacts:cloud_in_a_bottle 1 3
                artifacts:cowboy_hat 1 4
                artifacts:cross_necklace 1 2
                artifacts:crystal_heart 1 2
                artifacts:digging_claws 1 3
                artifacts:eternal_steak 1 3
                artifacts:everlasting_beef 1 3
                artifacts:feral_claws 1 3
                artifacts:fire_gauntlet 1 2
                artifacts:flame_pendant 1 3
                artifacts:flippers 1 4
                artifacts:golden_hook 1 3
                artifacts:helium_flamingo 1 3
                artifacts:kitty_slippers 1 4
                artifacts:lucky_scarf 1 3
                artifacts:night_vision_goggles 1 4
                artifacts:obsidian_skull 1 3
                artifacts:onion_ring 1 4
                artifacts:panic_necklace 1 4
                artifacts:pocket_piston 1 4
                artifacts:power_glove 1 2
                artifacts:rooted_boots 1 4
                artifacts:running_shoes 1 4
                artifacts:scarf_of_invisibility 1 2
                artifacts:shock_pendant 1 3
                artifacts:steadfast_spikes 1 4
                artifacts:superstitious_hat 1 3
                artifacts:thorn_pendant 1 3
                artifacts:universal_attractor 1 3
                artifacts:vampiric_glove 1 2
                artifacts:villager_hat 1 4
                artifacts:withered_bracelet 1 3
                relics:amphibian_boot 1 2
                relics:aqua_walker 1 2
                relics:bastion_ring 1 2
                relics:blazing_flask 1 1
                relics:chorus_inhibitor 1 2
                relics:drowned_belt 1 2
                relics:elytra_booster 1 1
                relics:enders_hand 1 2
                relics:holy_locket 1 2
                relics:hunter_belt 1 2
                relics:ice_breaker 1 2
                relics:ice_skates 1 2
                relics:jellyfish_necklace 1 2
                relics:leafy_ring 1 2
                relics:leather_belt 1 2
                relics:magic_mirror 1 1
                relics:magma_walker 1 2
                relics:midnight_robe 1 1
                relics:phantom_boot 1 2
                relics:rage_glove 1 1
                relics:reflection_necklace 1 1
                relics:roller_skates 1 2
                relics:spore_sack 1 2
                relics:springy_boot 1 2
                relics:wool_mitten 1 2
            '''),
            ('1-2', 1, '''
                enchanted_book:15-30 1 8
                minecraft:experience_bottle 8-16 6
                relics:relic_experience_bottle 1-3 5
                minecraft:ender_pearl 4-8 5
                minecraft:diamond 1-3 4
                minecraft:totem_of_undying 1 2
                minecraft:echo_shard 1-3 3
                minecraft:nautilus_shell 1-3 3
                minecraft:coast_armor_trim_smithing_template 1 1
                minecraft:dune_armor_trim_smithing_template 1 1
                minecraft:eye_armor_trim_smithing_template 1 1
                minecraft:sentry_armor_trim_smithing_template 1 1
                minecraft:archer_pottery_sherd 1-2 2
                minecraft:explorer_pottery_sherd 1-2 2
                minecraft:skull_banner_pattern 1 1
                twilightforest:charm_of_life_1 1 2
                twilightforest:charm_of_keeping_1 1 2
            '''),
        ]),
    'monster_hunter_basic': dict(
        tier='uncommon', theme='monster_hunter', title='Monster Hunter Basic Bag', model=5, body='#a83a36', emblem='sword',
        pools=[
            (1, 1, '''
                sword_blade@bone,flint,copper,bronze,iron 1 3
                knife_blade@bone,flint,copper,bronze,iron 1 3
                arrow_head@bone,flint,copper,bronze,iron 1 3
                bow_limb@bone,copper,bronze,iron 1 3
                tool_handle@bone,copper,bronze,iron 1 2
                cross_guard@bone,copper,bronze,iron 1 2
                plating_helmet@copper,bronze,iron 1 1
                plating_boots@copper,bronze,iron 1 1
            '''),
            (2, 1, '''
                minecraft:arrow 16-32 10
                minecraft:spectral_arrow 6-12 5
                minecraft:cooked_beef 6-10 7
                minecraft:golden_carrot 3-6 5
                minecraft:golden_apple 1 4
                potion:healing 1-2 4
                potion:regeneration 1 3
                potion:strength 1 3
                potion:swiftness 1 3
                potion:fire_resistance 1 3
                minecraft:torch 16-32 5
                minecraft:ender_pearl 1-3 4
                minecraft:milk_bucket 1 2
                minecraft:experience_bottle 3-6 5
                sharpening_kit@flint,bronze,iron 1 2
            '''),
            (1, 0.05, '''
                forgeweave:mending_moss 1 4
                minecraft:totem_of_undying 1 2
                katana_blade@iron 1 2
                glaive_blade@iron 1 2
            '''),
        ]),
    'monster_hunter_expert': dict(
        tier='epic', theme='monster_hunter', title='Monster Hunter Expert Bag', model=6, body='#a83a36', emblem='sword',
        upgrade='monster_hunter_basic', pools=[
            (1, 1, '''
                katana_blade@steel,cobalt,ardite,knightslime 1 3
                glaive_blade@steel,cobalt,ardite,knightslime 1 3
                large_sword_blade@steel,cobalt,ardite,knightslime 1 3
                war_mace_head@steel,cobalt,ardite,knightslime 1 3
                sword_blade@steel,cobalt,ardite,knightslime 1 2
                bow_limb@steel,cobalt,knightslime 1 2
                plating_helmet@steel,cobalt,ardite 1 2
                plating_chestplate@steel,cobalt,ardite 1 2
                plating_leggings@steel,cobalt,ardite 1 2
                plating_boots@steel,cobalt,ardite 1 2
            '''),
            (2, 1, '''
                minecraft:spectral_arrow 16-32 6
                minecraft:golden_carrot 8-16 6
                minecraft:golden_apple 2-4 6
                potion:strong_healing 1-3 4
                potion:strong_regeneration 1-2 3
                potion:strong_strength 1-2 3
                potion:long_swiftness 1-2 3
                potion:long_fire_resistance 1-2 3
                minecraft:ender_pearl 4-8 4
                minecraft:experience_bottle 8-16 5
                sharpening_kit@steel,cobalt 1 3
                forgeweave:mending_moss 1 3
                minecraft:totem_of_undying 1 2
            '''),
            (1, 0.05, '''
                katana_blade@manyullyn 1 2
                large_sword_blade@manyullyn 1 2
                war_mace_head@manyullyn 1 2
                plating_chestplate@manyullyn 1 2
                forgeweave:extra_modifier 1 5
                minecraft:enchanted_golden_apple 1 2
            '''),
        ]),
    'farmer_basic': dict(
        tier='common', theme='farmer', title='Farmer Basic Bag', model=7, body='#6f9a35', emblem='wheat', pools=[
            ('3-4', 1, '''
                crop:wheat 1-3 5
                crop:carrot 1-3 5
                crop:potato 1-3 5
                crop:beetroot 1-3 5
                fabcrops:crop_sticks 4-8 8
                fabcrops:mulch 4-8 6
                fabcrops:plant_fiber 4-8 5
                farmersdelight:cabbage_seeds 2-4 4
                farmersdelight:tomato_seeds 2-4 4
                farmersdelight:onion 2-4 4
                farmersdelight:rice 2-6 4
                farmersdelight:straw 4-8 4
                farmersdelight:organic_compost 2-4 5
                minecraft:pumpkin_seeds 2-4 4
                minecraft:melon_seeds 2-4 4
                minecraft:bone_meal 12-24 7
                minecraft:sugar_cane 4-8 4
                minecraft:cocoa_beans 2-6 3
                minecraft:sweet_berries 4-8 3
                minecraft:glow_berries 4-8 3
                minecraft:kelp 4-8 2
                minecraft:bamboo 6-12 3
                minecraft:cactus 2-6 3
                minecraft:brown_mushroom 2-4 2
                minecraft:red_mushroom 2-4 2
                minecraft:nether_wart 2-4 2
                minecraft:hay_block 2-4 3
                minecraft:water_bucket 1 2
            '''),
            (1, 0.1, '''
                crop:fabcrops:dandelion 1-2 4
                farmersdelight:rich_soil 1-2 4
                minecraft:torchflower_seeds 1-2 2
                mysticalagriculture:inferium_essence 4-8 3
            '''),
        ]),
    'farmer_expert': dict(
        tier='rare', theme='farmer', title='Farmer Expert Bag', model=8, body='#6f9a35', emblem='wheat', upgrade='farmer_basic',
        pools=[
            ('3-4', 1, '''
                crop:fabcrops:dandelion 1-3 5
                crop:fabcore:rubber_dandelion 1-3 5
                fabcrops:mulch 12-24 6
                fabcrops:crop_sticks 12-24 5
                fabcore:raw_rubber 8-16 5
                farmersdelight:rich_soil 2-6 6
                farmersdelight:organic_compost 6-12 4
                minecraft:bone_block 4-10 5
                minecraft:nether_wart 6-12 3
                minecraft:torchflower_seeds 1-3 3
                minecraft:pitcher_pod 1-3 3
                minecraft:honey_bottle 3-6 3
                minecraft:glistering_melon_slice 3-6 3
                minecraft:golden_carrot 6-12 4
                mysticalagriculture:inferium_essence 12-24 6
                mysticalagriculture:prudentium_essence 4-8 5
                mysticalagriculture:prosperity_shard 4-8 5
                mysticalagriculture:mystical_fertilizer 1-3 4
                mysticalagriculture:fertilized_essence 4-8 4
                mysticalagriculture:nature_agglomeratio 1-3 3
            '''),
            (1, 0.1, '''
                mysticalagriculture:tertium_essence 4-8 4
                mysticalagriculture:prosperity_seed_base 1-2 4
                mysticalagriculture:experience_capsule 1 2
                minecraft:sniffer_egg 1 2
                ars_nouveau:magebloom_crop 1-2 2
            '''),
        ]),
    'rancher_basic': dict(
        tier='uncommon', theme='rancher', title='Rancher Basic Bag', model=9, body='#d9a32a', emblem='bee', pools=[
            ('3-4', 1, '''
                productivebees:bee_cage 1-3 6
                productivebees:honey_treat 1-3 6
                productivebees:treat_on_a_stick 1 2
                productivebees:wax 4-8 5
                productivebees:sugarbag_honeycomb 2-4 4
                minecraft:honeycomb 4-8 6
                minecraft:honey_bottle 2-4 5
                minecraft:lead 1-2 5
                minecraft:name_tag 1 3
                minecraft:saddle 1 3
                minecraft:wheat 12-24 5
                minecraft:hay_block 3-6 4
                minecraft:egg 6-12 4
                minecraft:carrot 8-16 4
                minecraft:cod 4-8 4
                minecraft:white_wool 6-12 4
                minecraft:leather 4-8 5
                minecraft:feather 8-16 3
                farmersdelight:horse_feed 1-3 4
                farmersdelight:dog_food 1-3 4
                naturalist:capture_net 1 3
                naturalist:duck_egg 2-4 3
                naturalist:snail_shell 1-3 3
                alexsmobs:banana 2-4 3
                alexsmobs:maggot 3-6 3
                minecraft:poppy 4-8 3
            '''),
            (1, 0.1, '''
                productivebees:sturdy_bee_cage 1 4
                minecraft:turtle_egg 1-2 3
                minecraft:axolotl_bucket 1 2
                alexsmobs:emu_egg 1-2 2
                minecraft:bee_nest 1 2
            '''),
        ]),
    'rancher_expert': dict(
        tier='rare', theme='rancher', title='Rancher Expert Bag', model=10, body='#d9a32a', emblem='bee',
        upgrade='rancher_basic', pools=[
            ('3-4', 1, '''
                productivebees:sturdy_bee_cage 1-3 6
                productivebees:honey_treat 3-6 6
                productivebees:gene_bottle 1-2 4
                comb:iron 2-5 4
                comb:copper 2-5 4
                comb:gold 1-3 4
                comb:redstone 2-5 4
                comb:lapis 2-5 3
                comb:tin 2-5 3
                comb:coal 2-5 3
                minecraft:honey_block 2-6 5
                minecraft:golden_carrot 6-12 5
                minecraft:golden_apple 1-2 3
                minecraft:diamond_horse_armor 1 2
                minecraft:tropical_fish_bucket 1-2 4
                minecraft:name_tag 1-3 4
                minecraft:experience_bottle 6-12 4
                minecraft:armadillo_scute 1-3 3
                alexsmobs:bear_fur 1-3 3
                alexsmobs:emu_egg 1-2 3
                alexsmobs:lobster_tail 3-6 3
                alexsmobs:roadrunner_feather 1-3 3
                naturalist:tortoise_egg 1-2 2
                naturalist:ostrich_egg 1-2 2
            '''),
            (1, 0.1, '''
                comb:diamond 1-2 4
                comb:emerald 1-2 4
                naturalist:plush_bear 1 2
                alexsmobs:falconry_glove 1 2
                alexsmobs:novelty_hat 1 1
                alexsmobs:music_disc_daze 1 1
            '''),
        ]),
    'gourmet': dict(
        tier='uncommon', theme='gourmet', title='Gourmet Bag', model=11, body='#c9642d', emblem='bowl', pools=[
            ('4-6', 1, '''
                farmersdelight:apple_pie_slice 1-3 3
                farmersdelight:bacon_and_eggs 1-2 4
                farmersdelight:bacon_sandwich 1-2 4
                farmersdelight:baked_cod_stew 1-2 4
                farmersdelight:beef_stew 1-2 4
                farmersdelight:cabbage_rolls 1-2 4
                farmersdelight:chicken_sandwich 1-2 4
                farmersdelight:chicken_soup 1-2 4
                farmersdelight:chocolate_pie_slice 1-3 3
                farmersdelight:dumplings 1-2 4
                farmersdelight:egg_sandwich 1-2 4
                farmersdelight:fish_stew 1-2 4
                farmersdelight:fried_rice 1-2 4
                farmersdelight:fruit_salad 1-2 4
                farmersdelight:glow_berry_custard 1-2 4
                farmersdelight:grilled_salmon 1-2 4
                farmersdelight:hamburger 1-2 4
                farmersdelight:honey_glazed_ham 1 3
                farmersdelight:hot_cocoa 1-2 3
                farmersdelight:kelp_roll_slice 2-4 3
                farmersdelight:melon_popsicle 1-3 3
                farmersdelight:mixed_salad 1-2 4
                farmersdelight:mushroom_rice 1-2 4
                farmersdelight:mutton_wrap 1-2 4
                farmersdelight:nether_salad 1-2 3
                farmersdelight:noodle_soup 1-2 4
                farmersdelight:pasta_with_meatballs 1-2 4
                farmersdelight:pasta_with_mutton_chop 1-2 4
                farmersdelight:pumpkin_soup 1-2 4
                farmersdelight:ratatouille 1-2 4
                farmersdelight:roast_chicken 1 3
                farmersdelight:roasted_mutton_chops 1-2 4
                farmersdelight:salmon_roll 2-4 3
                farmersdelight:shepherds_pie 1 3
                farmersdelight:squid_ink_pasta 1-2 4
                farmersdelight:steak_and_potatoes 1-2 4
                farmersdelight:stuffed_potato 1-2 4
                farmersdelight:stuffed_pumpkin 1 3
                farmersdelight:sweet_berry_cheesecake_slice 1-3 3
                farmersdelight:vegetable_noodles 1-2 4
                farmersdelight:vegetable_soup 1-2 4
                twilightforest:berry_medley 1-2 2
                alexsmobs:shrimp_fried_rice 1 2
                alexsmobs:kangaroo_burger 1 2
                ars_nouveau:source_berry_pie 1 2
            '''),
            (1, 0.1, '''
                farmersdelight:gleaming_salad 1 4
                minecraft:enchanted_golden_apple 1 1
                minecraft:golden_apple 1-2 4
                minecraft:cake 1 3
            '''),
        ]),
    'trash': dict(
        tier='common', theme='trash', title='Trash Bag', model=14, body='#6d6f66', emblem='fish_bone', pools=[
            ('4-7', 1, '''
                minecraft:stick 1-12 6
                minecraft:rotten_flesh 2-8 7
                minecraft:bone 1-5 6
                minecraft:dead_bush 1-3 6
                minecraft:poisonous_potato 1-4 6
                minecraft:gravel 3-16 5
                minecraft:dirt 4-24 5
                minecraft:cobweb 1-4 4
                minecraft:string 1-5 5
                minecraft:bowl 1-6 5
                minecraft:glass_bottle 1-4 5
                minecraft:paper 1-6 4
                minecraft:leather 1-3 3
                minecraft:leather_boots 1 3
                minecraft:leather_helmet 1 2
                minecraft:lever 1-4 4
                minecraft:stone_pressure_plate 1-3 3
                minecraft:flower_pot 1-3 3
                minecraft:ink_sac 1-4 3
                minecraft:spider_eye 1-3 4
                minecraft:pufferfish 1-2 3
                minecraft:iron_nugget 1-7 4
                minecraft:oak_sapling 1-4 3
                minecraft:cactus 1-4 3
                fabcore:slag 2-8 6
                farmersdelight:rotten_tomato 1-6 6
                farmersdelight:straw 2-8 5
                farmersdelight:tree_bark 1-6 5
                farmersdelight:canvas_rug 1-2 3
                create:cardboard 1-6 5
                create:cardboard_sword 1 3
                create:cardboard_helmet 1 2
                starcatcher:boot 1 5
                starcatcher:mossy_boot 1 4
                starcatcher:broken_bottle 1-2 5
                starcatcher:fish_bones 1-3 5
                starcatcher:dried_seaweed 1-5 4
                starcatcher:rusty_hook 1 3
                alexsmobs:banana_peel 1-4 6
                alexsmobs:maggot 1-5 5
                alexsmobs:cockroach_wing_fragment 1-3 3
                alexsmobs:novelty_hat 1 1
                alexsmobs:pocket_sand 4-12 3
                naturalist:snail_shell 1-3 3
                naturalist:tooth 1-3 3
                naturalist:plush_bear 1 1
                twilightforest:raven_feather 1-3 3
                bookofdragons:sheep_plush 1 1
                bookofdragons:steak_plush 1 1
                bookofdragons:fish_plush 1 1
                botania:cosmetic_groucho_glasses 1 1
                botania:cosmetic_googly_eyes 1 1
                botania:cosmetic_thick_eyebrows 1 1
            '''),
            # Somebody threw away the wrong thing.
            (1, 0.06, '''
                minecraft:diamond 1 4
                minecraft:emerald 1-2 5
                minecraft:gold_ingot 1-3 6
                minecraft:ender_pearl 1-2 5
                minecraft:golden_apple 1 3
                minecraft:experience_bottle 2-6 5
                minecraft:creeper_head 1 2
                minecraft:music_disc_11 1 2
            '''),
        ]),
    'network_basic': dict(
        tier='rare', theme='network', title='Network Engineer Basic Bag', model=12, body='#4fa3b8', emblem='chip', pools=[
            ('2-3', 1, '''
                ae2:certus_quartz_crystal 8-16 7
                ae2:charged_certus_quartz_crystal 4-8 6
                ae2:fluix_crystal 4-10 7
                ae2:certus_quartz_dust 4-10 4
                ae2:sky_stone_block 8-16 4
                ae2:quartz_glass 4-8 4
                ae2:quartz_fiber 3-6 5
                ae2:fluix_glass_cable 6-12 6
                ae2:fluix_covered_cable 4-8 4
                ae2:fluix_smart_cable 4-8 4
                ae2:logic_processor 1-3 5
                ae2:calculation_processor 1-3 5
                ae2:engineering_processor 1-2 4
                ae2:blank_pattern 4-8 5
                ae2:cable_anchor 4-8 2
                minecraft:redstone 16-32 4
                minecraft:ender_pearl 2-4 4
            '''),
            (1, 0.4, '''
                ae2:cell_component_1k 1-2 5
                ae2:cell_component_4k 1 3
                ae2:item_cell_housing 1-2 4
                ae2:formation_core 1-2 4
                ae2:annihilation_core 1-2 4
                ae2:basic_card 1-2 4
                ae2:fuzzy_card 1 2
                ae2:capacity_card 1 2
                ae2:import_bus 1 3
                ae2:export_bus 1 3
                ae2:me_p2p_tunnel 1 2
                ae2:meteorite_compass 1 2
            '''),
        ]),
    'network_expert': dict(
        tier='legendary', theme='network', title='Network Engineer Expert Bag', model=13, body='#4fa3b8', emblem='chip',
        upgrade='network_basic', pools=[
            ('2-3', 1, '''
                ae2:fluix_crystal 16-32 6
                ae2:fluix_smart_dense_cable 6-12 4
                ae2:logic_processor 4-8 6
                ae2:calculation_processor 4-8 6
                ae2:engineering_processor 3-6 5
                ae2:fluix_pearl 1-3 5
                ae2:ender_dust 4-8 4
                ae2:blank_pattern 12-24 4
                ae2:advanced_card 2-4 5
                ae2:crafting_unit 2-4 5
                ae2:matter_ball 8-16 2
                extendedae:entro_crystal 2-6 5
                extendedae:concurrent_processor 1-3 5
                advanced_ae:quantum_infused_dust 1-3 3
                extendedae:machine_frame 1-2 4
            '''),
            (1, 0.4, '''
                ae2:cell_component_16k 1-2 5
                ae2:cell_component_64k 1 4
                ae2:cell_component_256k 1 1
                ae2:speed_card 1-2 4
                ae2:capacity_card 1-2 3
                ae2:crafting_card 1 3
                ae2:energy_card 1 3
                ae2:wireless_booster 1-3 3
                ae2:quantum_entangled_singularity 1 2
                extendedae:assembler_matrix_frame 1-2 3
                advanced_ae:quantum_alloy 1-2 2
            '''),
        ]),
    'prospector_basic': dict(
        tier='uncommon', theme='prospector', title='Prospector Basic Bag', model=15, body='#8a6a4a', emblem='pickaxe', pools=[
            ('2-3', 1, '''
                minecraft:raw_iron 6-12 6
                minecraft:raw_copper 8-16 5
                minecraft:raw_gold 2-5 4
                minecraft:coal 12-24 5
                ftbmaterials:tin_raw_ore 6-12 5
                ftbmaterials:zinc_raw_ore 6-12 5
                ftbmaterials:lead_raw_ore 6-12 5
                ftbmaterials:silver_raw_ore 2-5 3
                ftbmaterials:nickel_raw_ore 2-5 3
                ftbmaterials:fluorite_gem 2-6 3
                ftbmaterials:cinnabar_gem 2-4 2
                minecraft:redstone 8-16 4
                minecraft:lapis_lazuli 6-12 3
                minecraft:amethyst_shard 4-8 3
                minecraft:flint 6-12 2
                minecraft:torch 24-48 5
                minecraft:ladder 12-24 3
                minecraft:rail 12-24 3
                minecraft:cooked_beef 4-8 3
            '''),
            (1, 0.6, '''
                pickaxe_head@bronze,iron 1 4
                shovel_head@bronze,iron 1 3
                hammer_head@bronze,iron 1 3
                excavator_head@bronze,iron 1 3
                tough_tool_rod@bronze,iron 1 2
                sharpening_kit@bronze,iron 1 3
                fabores:prospector_hammer 1 6
                minecraft:tnt 2-4 6
                minecraft:minecart 1 3
                minecraft:lantern 2-4 4
                potion:night_vision 1 4
            '''),
            (1, 0.08, '''
                minecraft:diamond 1 5
                minecraft:emerald 1-3 4
                ftbmaterials:ruby_gem 1-2 3
                ftbmaterials:sapphire_gem 1-2 3
                artifacts:pickaxe_heater 1 1
            '''),
        ]),
    'prospector_expert': dict(
        tier='epic', theme='prospector', title='Prospector Expert Bag', model=16, body='#8a6a4a', emblem='pickaxe',
        upgrade='prospector_basic', pools=[
            ('2-3', 1, '''
                minecraft:raw_iron 24-48 5
                minecraft:raw_copper 24-48 5
                minecraft:raw_gold 8-16 5
                ftbmaterials:tin_raw_ore 16-32 5
                ftbmaterials:zinc_raw_ore 16-32 4
                ftbmaterials:lead_raw_ore 16-32 4
                ftbmaterials:silver_raw_ore 6-12 4
                ftbmaterials:nickel_raw_ore 6-12 4
                ftbmaterials:antimony_raw_ore 4-8 3
                ftbmaterials:tungsten_raw_ore 2-5 3
                ftbmaterials:osmium_raw_ore 8-16 5
                ftbmaterials:uranium_raw_ore 4-8 3
                ftbmaterials:fluorite_gem 8-16 3
                ftbmaterials:cinnabar_gem 6-12 3
                minecraft:quartz 16-32 4
                minecraft:redstone 32-64 4
                minecraft:lapis_lazuli 24-48 3
                minecraft:tnt 8-16 4
            '''),
            (1, 0.6, '''
                pickaxe_head@steel,cobalt 1 3
                hammer_head@steel,cobalt 1 3
                excavator_head@steel,cobalt 1 3
                vein_hammer_head@steel,cobalt 1 3
                sharpening_kit@steel,cobalt 1 2
                minecraft:diamond 1-3 6
                minecraft:emerald 3-6 4
                ftbmaterials:ruby_gem 2-4 4
                ftbmaterials:sapphire_gem 2-4 4
                potion:long_night_vision 1 4
                potion:long_fire_resistance 1 4
                minecraft:experience_bottle 8-14 4
            '''),
            (1, 0.1, '''
                forgeweave:raw_cobalt 2-4 4
                forgeweave:expander_h 1 3
                forgeweave:expander_w 1 3
                forgeweave:silky_jewel 1 2
                minecraft:diamond 4-6 3
                artifacts:digging_claws 1 1
            '''),
        ]),
    'mechanic_basic': dict(
        tier='uncommon', theme='mechanic', title='Mechanic Basic Bag', model=17, body='#5f7382', emblem='cog', pools=[
            ('3-4', 1, '''
                create:andesite_alloy 8-16 7
                create:shaft 8-16 6
                create:cogwheel 4-8 6
                create:large_cogwheel 2-4 5
                create:belt_connector 1-3 5
                create:andesite_casing 2-4 5
                create:gearbox 1-2 4
                create:encased_chain_drive 2-4 3
                create:clutch 1-2 2
                create:gearshift 1-2 2
                create:chute 2-4 3
                create:andesite_funnel 2-4 4
                create:fluid_pipe 4-8 4
                create:depot 1-2 3
                create:metal_girder 4-8 3
                create:white_sail 4-8 3
                create:super_glue 1 3
                ftbmaterials:iron_plate 4-8 3
                ftbmaterials:zinc_ingot 4-8 4
                minecraft:dried_kelp 8-16 2
                bits_n_bobs:cogwheel_chain_carriage 1-2 1
            '''),
            (1, 0.3, '''
                create:goggles 1 4
                create:wrench 1 3
                create:hand_crank 1 3
                create:water_wheel 1 4
                create:encased_fan 1 3
                create:mechanical_saw 1 2
                create:mechanical_drill 1 2
                create:millstone 1 2
                create:cuckoo_clock 1 2
                create:desk_bell 1 2
                create:clipboard 1-2 2
                create:builders_tea 2-4 4
            '''),
        ]),
    'mechanic_expert': dict(
        tier='epic', theme='mechanic', title='Mechanic Expert Bag', model=18, body='#5f7382', emblem='cog',
        upgrade='mechanic_basic', pools=[
            ('3-4', 1, '''
                ftbmaterials:brass_ingot 6-12 6
                create:brass_casing 2-6 5
                create:electron_tube 3-6 5
                create:andesite_alloy 24-48 4
                create:brass_funnel 2-4 4
                create:brass_tunnel 1-3 3
                create:smart_chute 1-2 3
                create:redstone_link 2-4 3
                create:fluid_tank 2-4 4
                create:item_vault 2-4 3
                create:mechanical_pump 1-3 3
                create:track 16-32 3
                create:railway_casing 1-3 2
                aeronautics:white_envelope 16-32 4
                aeronautics:orange_envelope 16-32 2
                aeronautics:red_envelope 16-32 2
                aeronautics:light_blue_envelope 16-32 2
                aeronautics:wooden_propeller 1-2 4
                aeronautics:andesite_propeller 1-2 4
                simulated:rope_coupling 2-4 3
                simulated:white_symmetric_sail 6-12 3
                simulated:spring 2-4 2
                offroad:tire 2-4 3
            '''),
            (1, 0.4, '''
                create:precision_mechanism 1 4
                create:rotation_speed_controller 1 2
                create:mechanical_arm 1 2
                create:deployer 1-2 3
                aeronautics:adjustable_burner 1 4
                aeronautics:propeller_bearing 1-2 4
                aeronautics:smart_propeller 1 2
                aeronautics:aviators_goggles 1 3
                aeronautics:mounted_potato_cannon 1 2
                aeronautics:music_disc_cloud_skipper 1 1
                simulated:steering_wheel 1 3
                simulated:altitude_sensor 1 3
                simulated:navigation_table 1 2
                simulated:rope_winch 1 3
                offroad:wheel_mount 2-4 3
            '''),
        ]),
    'builder': dict(
        tier='common', theme='builder', title='Builder Bag', model=19, body='#c47a5a', emblem='house', pools=[
            ('3-4', 1, '''
                chipped:basket_woven_oak_planks 16-32 3
                chipped:brick_bond_spruce_planks 16-32 3
                chipped:boxed_dark_oak_planks 16-32 3
                chipped:bordered_bricks 16-32 3
                chipped:carved_bricks 16-32 3
                chipped:cobbled_bricks 16-32 3
                chipped:bordered_mossy_stone_bricks 16-32 3
                chipped:carved_mud_bricks 16-32 2
                chipped:bolted_light_gray_concrete 16-32 3
                chipped:big_lantern 2-6 3
                chipped:bulbed_sea_lantern 2-6 3
                chipped:blocky_white_wool 8-16 2
                chipped:ancient_oak_bookshelf 2-6 3
                createdeco:blue_bricks 16-32 3
                createdeco:dean_bricks 16-32 3
                createdeco:dusk_bricks 16-32 3
                createdeco:pearl_bricks 16-32 3
                createdeco:scarlet_bricks 16-32 3
                createdeco:umber_bricks 16-32 3
                createdeco:andesite_catwalk 8-16 3
                createdeco:andesite_catwalk_railing 8-16 3
                createdeco:andesite_support 4-8 2
                createdeco:andesite_window 8-16 3
                createdeco:industrial_iron_bars 8-16 3
                createdeco:blue_iron_lamp 2-6 2
                createdeco:green_iron_lamp 2-6 2
                createdeco:decal_warning 2-6 2
                createdeco:decal_electrical 2-6 1
                createdeco:decal_radioactive 2-6 1
                framedblocks:framed_cube 8-16 4
                framedblocks:framed_slope 8-16 4
                framedblocks:framed_stairs 8-16 3
                framedblocks:framed_panel 8-16 3
                framedblocks:framed_slab 8-16 3
                framedblocks:framed_glowing_cube 2-6 2
                framedblocks:framed_lantern 2-6 2
                minecraft:light_gray_concrete 24-48 3
                minecraft:white_concrete 24-48 3
                minecraft:terracotta 16-32 2
                minecraft:glass 16-32 3
                minecraft:flower_pot 2-4 2
            '''),
            (1, 0.15, '''
                chipped:carpenters_table 1 3
                chipped:mason_table 1 3
                chipped:glassblower 1 3
                framedblocks:framed_hammer 1 3
                framedblocks:framed_wrench 1 2
                framedblocks:framed_secret_storage 1 2
                minecraft:painting 2-4 4
                minecraft:pink_petals 4-8 3
                minecraft:cherry_sapling 1-3 3
            '''),
        ]),
    # Model 26: the gem bags have 20 to 25.
    'explorer': dict(
        tier='uncommon', theme='explorer', title='Explorer Bag', model=26, body='#3f7fae', emblem='compass', pools=[
            ('3-4', 1, '''
                minecraft:ender_pearl 2-4 5
                minecraft:torch 32-64 6
                minecraft:map 1-2 3
                minecraft:scaffolding 16-32 4
                minecraft:ladder 16-32 3
                minecraft:firework_rocket 4-8 3
                minecraft:glow_berries 8-16 3
                minecraft:golden_carrot 4-8 5
                minecraft:cooked_beef 6-12 5
                minecraft:honey_bottle 2-4 3
                minecraft:pumpkin_pie 4-8 4
                minecraft:milk_bucket 1 2
                minecraft:lead 1-2 2
                minecraft:arrow 16-32 4
                farmersdelight:rope 8-16 3
                farmersdelight:steak_and_potatoes 1-2 4
                exposure:black_and_white_film 1-2 4
                exposure:color_film 1 3
                potion:night_vision 1-2 5
                potion:water_breathing 1-2 5
                potion:slow_falling 1-2 5
                potion:swiftness 1-2 5
                potion:fire_resistance 1-2 5
                potion:leaping 1 3
                potion:invisibility 1 3
                potion:healing 1-2 5
            '''),
            (1, 0.25, '''
                minecraft:compass 1 4
                minecraft:spyglass 1 4
                minecraft:recovery_compass 1 2
                minecraft:golden_apple 1-2 5
                minecraft:saddle 1 2
                minecraft:name_tag 1 2
                exposure:high_sensitivity_color_film 1 3
                exposure:camera_stand 1 2
                explorerscompass:explorerscompass 1 2
                naturescompass:naturescompass 1 2
                sophisticatedbackpacks:backpack 1 2
                sophisticatedbackpacks:pickup_upgrade 1 2
                sophisticatedbackpacks:feeding_upgrade 1 2
            '''),
        ]),
}

# ---------------------------------------------------------------------------------------------------- gem bags
# One bag for each tier, with gems of Apotheosis of the purity that belongs to it. Weights: this purity, the one before,
# the one after.

PURITIES = ['cracked', 'chipped', 'flawed', 'normal', 'flawless', 'perfect']
PURITY_WEIGHTS = (16, 3, 1)
# gem: the lowest purity it exists in
GEMS = {
    'core/ballast': 'cracked', 'core/brawlers': 'cracked', 'core/breach': 'cracked', 'core/combatant': 'cracked',
    'core/guardian': 'cracked', 'core/lightning': 'cracked', 'core/lunar': 'cracked', 'core/samurai': 'cracked',
    'core/slipstream': 'cracked', 'core/solar': 'cracked', 'core/splendor': 'cracked', 'core/tyrannical': 'cracked',
    'core/warlord': 'cracked',
    'overworld/earth': 'flawed', 'overworld/royalty': 'flawed', 'overworld/verdant_ruin': 'flawed',
    'the_nether/blood_lord': 'flawed', 'the_nether/inferno': 'flawed', 'the_nether/molten_breach': 'flawed',
    'twilight/forest': 'flawed', 'twilight/queen': 'flawed',
    'the_end/mageslayer': 'normal', 'the_end/endersurge': 'flawless',
}
GEM_TITLES = ['Cracked', 'Chipped', 'Flawed', 'Normal', 'Flawless', 'Perfect']
GEM_MODEL = 20
GEM_EXTRAS = {
    'common': (0.5, 'apotheosis:gem_dust 1-3 6\nminecraft:amethyst_shard 2-6 6'),
    'uncommon': (0.5, 'apotheosis:gem_dust 2-4 8\napotheosis:sigil_of_withdrawal 1 1\nminecraft:amethyst_shard 4-8 4'),
    'rare': (0.5, 'apotheosis:gem_dust 3-6 8\napotheosis:sigil_of_withdrawal 1 2\napotheosis:sigil_of_socketing 1 1'),
    'epic': (0.5, 'apotheosis:gem_dust 4-8 8\napotheosis:sigil_of_withdrawal 1-2 2\napotheosis:sigil_of_socketing 1 2'),
    'legendary': (0.5, 'apotheosis:gem_dust 6-12 8\napotheosis:sigil_of_socketing 1 3\napotheosis:sigil_of_enhancement 1 2'),
    'mythic': (0.5, 'apotheosis:gem_dust 8-16 6\napotheosis:sigil_of_socketing 1-2 3\napotheosis:sigil_of_enhancement 1-2 3'),
}

# ---------------------------------------------------------------------------------------------------- bosses
# Loot tables of the bosses, which drop a Relic Collector Bag with this chance.

# Creatures of the night carry Trash Bags, when a player kills them.
TRASH_CHANCE = 0.06
TRASH_MOBS = ['minecraft:entities/' + m for m in ('zombie', 'husk', 'drowned', 'zombie_villager', 'skeleton', 'stray', 'bogged',
                                                  'spider', 'cave_spider', 'creeper', 'witch', 'pillager')]
# Bosses drop a Relic Collector Bag.
BOSS_CHANCE = 0.5
# Bosses also carry Abominable Energy for Fargo's Talismans, which otherwise is only in the chests of its dungeon.
BOSS_ENERGY = '8-12'
BOSSES = ['twilightforest:entities/' + b for b in ('naga', 'lich', 'minoshroom', 'hydra', 'ur_ghast', 'alpha_yeti', 'snow_queen')] \
    + ['cataclysm:entities/' + b for b in ('netherite_monstrosity', 'ignis', 'ancient_remnant', 'maledictus', 'ender_guardian', 'the_harbinger',
                                               'the_leviathan', 'scylla')] \
    + ['remnants:entities/' + b for b in ('gravebound_warden', 'forgotten_watcher', 'hollow_sovereign')] \
    + ['alexsmobs:entities/void_worm']
