"""Gives the machines in the instance their own controller model and their name as UI title, without regenerating
them (so changes made in the MBD2 editor stay): python -I patch_controllers.py <instance>. Close Minecraft first,
the editor would save over the change."""
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
import nbtio  # noqa: E402
from mbd2gen import set_controller_model, set_ui_title  # noqa: E402

MACHINES = ['wooden_sluice', 'stamp_mill', 'clay_kiln', 'washing_trommel', 'jig_table', 'smelting_pit',
            'crucible_furnace', 'foundry', 'edge_runner_mill', 'roasting_kiln', 'lime_kiln', 'bloomery', 'hammer_mill',
            'jaw_crusher', 'sinter_plant', 'coking_oven', 'blast_furnace', 'bessemer_converter', 'steam_hammer', 'boiler', 'blowing_engine',
            'jumbo_dynamo', 'electrolyzer', 'chemical_reactor', 'haber_bosch_converter', 'steam_cracker',
            'ball_mill', 'leaching_plant', 'calciner', 'electrolytic_cell', 'extrusion_press',
            'magnet_separator', 'slag_furnace', 'chlorinator', 'air_separator', 'kroll_reactor', 'vacuum_remelter', 'rolling_mill',
            'arc_furnace', 'carbon_oven', 'resin_reactor', 'siemens_reactor', 'crystal_puller', 'autoclave',
            'coagulation_vat', 'rubber_mixing_mill', 'vulcanizer', 'cable_coater', 'polymerization_reactor',
            'assembler', 'wafer_saw', 'lapping_machine', 'oxidation_furnace', 'spin_coater', 'lithography_stepper',
            'wet_bench', 'ion_implanter', 'sputter_chamber', 'packaging_line']


def main(instance):
    for name in MACHINES:
        p = os.path.join(instance, 'ldlib2', 'assets', 'mbd2', 'multiblock', f'{name}.mb')
        tag = nbtio.load(p)
        d = tag['data']['definition']
        set_controller_model(d, name)
        set_ui_title(d, name)
        nbtio.save(p, tag)
        print(p)


if __name__ == '__main__':
    main(sys.argv[1])
