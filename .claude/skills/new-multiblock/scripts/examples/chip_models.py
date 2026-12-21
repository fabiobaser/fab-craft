"""The GeckoLib models of the Assembler and the chip production machines (chip_machines.py): the first five in
chip_models_a.py, the others in chip_models_b.py.

    python -I chip_models.py <out dir> [<name>...]   writes <out>/<name>/<name>.bbmodel
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
import chip_models_a  # noqa: E402
import chip_models_b  # noqa: E402

MACHINES = {**chip_models_a.MACHINES, **chip_models_b.MACHINES}

if __name__ == '__main__':
    out = sys.argv[1]
    for n in sys.argv[2:] or MACHINES:
        model = MACHINES[n]()
        os.makedirs(os.path.join(out, n), exist_ok=True)
        print(n, model.save(os.path.join(out, n, f'{n}.bbmodel'), os.path.join(out, n, f'{n}.png')), 'cubes')
