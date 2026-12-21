"""Guide book and wiki pages of the machines of chip_machines.py, made from their specification, so the recipe tables
match the machines:

    python -I chip_pages.py <fab-mods repository>

Writes guide/machines/<name>.md (with the scene placeholders guide_scenes.py fills) and the wiki page
apps/wiki/docs/fab-core/stage-<n>/<name-with-dashes>.md. Run guide_scenes.py before it, so the wiki gets the scenes
too; a page that exists is written again (the texts live here).
"""
import os
import re
import shutil
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
from chip_machines import MACHINES  # noqa: E402

VERSION = '0.24.0'
CASING = {5: 'fabcore:steel_casing', 7: 'fabcore:titanium_casing'}
CASING_NAME = {5: 'Steel Casing', 7: 'Titanium Casing'}
FLUIDS = {'minecraft:water': 'Water', 'fabcore:photoresist': 'Photoresist', 'fabcore:epoxy_resin': 'Epoxy Resin',
          'mekanism:oxygen': 'Oxygen', 'mekanism:hydrofluoric_acid': 'Hydrofluoric Acid', 'fabcore:argon': 'Argon'}
TYPE_NAMES = {'logic': 'Logic', 'memory': 'Memory', 'processor': 'Processor', 'quantum': 'Quantum'}

TEXT = {
    'assembler': ('The Assembler puts components together: everything from a Conductor to the Quantum Circuit. It '
                  'makes twice as much as the hand recipe of the same part, and the three digital circuits come '
                  'only from it.',
                  'An assembly cell is a production line in a box. Parts arrive in trays or on a belt, robot arms '
                  'pick them up, turn them and place them, and screwdrivers, presses and soldering heads join them. '
                  'Because the arms always grip the same way, they waste nothing and never get tired, so a factory '
                  'gets more good parts out of the same material than a worker at a bench.\n\n'
                  'In the game, the Assembler runs on FE. Put the ingredients of a component in its input slots, in '
                  'any order: it finds the recipe by itself. Its arms swing over the belt while it works.'),
    'wafer_saw': ('The Wafer Saw slices a silicon boule into eight Silicon Wafers, the first step of the chip '
                  'production, and at the end cuts a finished wafer into eight Dies.',
                  'A silicon boule is a single crystal as long as an arm. A saw with a thin wire or a blade edged with '
                  'diamond cuts it into slices less than a millimetre thick, while water cools the cut and washes the '
                  'dust away. At the end of the production the same kind of saw cuts the finished wafer along the '
                  'lines between the chips, and each piece, a die, becomes one chip.\n\n'
                  'In the game, the Wafer Saw runs on FE and needs water. A Die keeps the type of its wafer.'),
    'lapping_machine': ('The Lapping Machine grinds the sawn wafers flat and smooth: four Silicon Wafers become four '
                        'Polished Wafers.',
                        'Sawing leaves marks and bends in the slices. A lapping machine presses the wafers in '
                        'carriers onto a large turning plate, while a slurry of water and a hard abrasive powder '
                        'grinds away the damaged layer. A finer polish follows, until the surface is flatter than '
                        'a mirror: the light of the lithography would blur on the smallest bump.\n\n'
                        'In the game, the Lapping Machine runs on FE and uses Alumina as the abrasive and water.'),
    'oxidation_furnace': ('The Oxidation Furnace grows a thin glass layer on the wafers: four Polished Wafers '
                          'become four Oxidized Wafers.',
                          'In a long quartz tube, heated to about 1000 °C, oxygen flows over the wafers. It joins '
                          'with the silicon on the surface into silicon dioxide, a thin layer of glass that '
                          'insulates and protects. Its thickness is set by the heat and the time, to a few '
                          'billionths of a metre.\n\n'
                          'In the game, the Oxidation Furnace runs on FE and takes oxygen from Mekanism. Its heater '
                          'zones glow while it works.'),
    'spin_coater': ('The Spin Coater spreads Photoresist on the wafers: four Oxidized Wafers become four Coated '
                    'Wafers.',
                    'Photoresist is a liquid that changes where light falls on it. A drop of it goes on the middle '
                    'of the wafer, and the wafer spins thousands of times a minute: the liquid runs outwards into '
                    'a perfectly even film, and the rest flies off into the bowl. A short bake then dries the film.\n\n'
                    'In the game, the Spin Coater runs on FE and takes Photoresist.'),
    'lithography_stepper': ('The Lithography Stepper projects the pattern of a chip onto the coated wafers. Its '
                            'Photomask decides the type of the wafer: Logic, Memory, Processor or Quantum.',
                            'The pattern of a chip is drawn on a photomask, a glass plate with a layer of chrome. '
                            'The stepper shines ultraviolet light through the mask and a lens that makes the image '
                            'smaller, onto one spot of the wafer. Then the stage moves the wafer one step and '
                            'exposes the next spot, until the whole wafer is covered: step and repeat. The best of '
                            'these machines are among the most precise things people have built.\n\n'
                            'In the game, the Lithography Stepper runs on FE. Put a Photomask in with the wafers: it '
                            'is not used up. From here on, every wafer carries its type, and the machines after it '
                            'keep it; the tooltip shows type and step.'),
    'wet_bench': ('The Wet Bench etches the exposed pattern into the wafers: four Exposed Wafers become four Etched '
                  'Wafers of the same type.',
                  'After the exposure, a developer washes the lit photoresist away. Where the glass layer is now '
                  'bare, hydrofluoric acid eats it away, while the resist protects the rest. A robot dips the '
                  'wafers in their cassette from bath to bath: developer, rinse, acid, rinse.\n\n'
                  'In the game, the Wet Bench runs on FE and takes Hydrofluoric Acid from Mekanism.'),
    'ion_implanter': ('The Ion Implanter dopes the etched wafers with phosphorus and boron, which makes the silicon '
                      'conduct in the right places: four Etched Wafers become four Doped Wafers.',
                      'An ion source turns phosphorus or boron into charged atoms. A strong magnet bends their beam '
                      'and lets only the wanted atoms through, an electric field speeds them up, and they shoot '
                      'into the wafer where the etched pattern leaves the silicon bare. Each kind of doping makes '
                      'the silicon carry current in a different way; where both meet, a transistor forms.\n\n'
                      'In the game, the Ion Implanter runs on FE and takes Phosphorus and Boron. Quantum wafers also '
                      'need platinum.'),
    'sputter_chamber': ('The Sputter Chamber lays the metal wiring on the wafers: four Doped Wafers become four '
                        'Metallized Wafers, the finished wafers.',
                        'In a vacuum chamber, argon is turned into a glowing plasma. Its ions hit a plate of '
                        'aluminium and knock atoms out of it, which settle on the wafer as a thin, even metal film. '
                        'Etched like the layers before, it becomes the wires that join the transistors.\n\n'
                        'In the game, the Sputter Chamber runs on FE and takes an aluminium nugget and argon. The '
                        'plasma glows in its view ports while it works.'),
    'packaging_line': ('The Packaging Line turns a Die into a chip: a Logic, Memory, Processor or Quantum Die becomes '
                       'Logic Gates, a Memory Chip, a Processing Unit or a Quantum Chip.',
                       'A die is too small and too fragile to be used as it is. A bonder glues it onto a lead frame, '
                       'fine gold wires join its pads to the legs of the frame, and a press moulds it into a block '
                       'of black epoxy. The legs are cut apart, bent and marked, and the chip is ready.\n\n'
                       'In the game, the Packaging Line runs on FE and takes a Lead Frame and Epoxy Resin.'),
}
ORDER = ['wafer_saw', 'lapping_machine', 'oxidation_furnace', 'spin_coater', 'lithography_stepper', 'wet_bench',
         'ion_implanter', 'sputter_chamber', 'wafer_saw', 'packaging_line']
NEIGHBOURS = {
    'wafer_saw': (['crystal_puller'], ['lapping_machine', 'packaging_line']),
    'lapping_machine': (['wafer_saw'], ['oxidation_furnace']),
    'oxidation_furnace': (['lapping_machine'], ['spin_coater']),
    'spin_coater': (['oxidation_furnace'], ['lithography_stepper']),
    'lithography_stepper': (['spin_coater'], ['wet_bench']),
    'wet_bench': (['lithography_stepper'], ['ion_implanter']),
    'ion_implanter': (['wet_bench'], ['sputter_chamber']),
    'sputter_chamber': (['ion_implanter'], ['wafer_saw']),
    'packaging_line': (['wafer_saw'], ['assembler']),
    'assembler': ([], []),
}
TITLES = {m['name']: m['title'] for m in MACHINES}
TITLES['crystal_puller'] = 'Crystal Puller'
STAGE = {m['name']: m['stage'] for m in MACHINES}
STAGE['crystal_puller'] = 7


def plural(word, n):
    if n == 1:
        return word
    return word[:-1] + 'ies' if word.endswith('y') else word + 's'


def entry(e, wiki):
    """One ingredient of a recipe as text of the page."""
    link = (lambda i: f'<Item id="{i}" />') if wiki else (lambda i: f'<ItemLink id="{i}" />')
    kind = e[0]
    if kind == 'item':
        ident, n = e[1], e[2]
        if ident.startswith('#'):
            form, _, metal = ident[3:].partition('/')
            if not metal:
                return f'{n} {plural(form.replace("_", " ")[:-1], n)}' if n > 1 else form.replace('_', ' ')[:-1]
            noun = {'plates': 'plate', 'rods': 'rod', 'nuggets': 'nugget', 'wires': 'wire', 'blades': 'blade',
                    'gems': '', 'dusts': 'dust', 'glass_panes': 'glass pane', 'gears': 'gear'}[form]
            metal = {'aluminum': 'aluminium'}.get(metal, metal).replace('_', ' ')
            text = f'{metal} {plural(noun, n)}'.strip() if noun else plural(metal, n)
            return f'{n} {text}' if n > 1 else text
        text = link(ident)
        if len(e) > 4 and e[4]:
            text += f' ({TYPE_NAMES[e[4]["fabcore:wafer_type"]]})'
        if len(e) > 3 and e[3] == 0.0:
            text += ' (not used up)'
        return f'{n} {text}' if n > 1 else text
    if kind in ('fluid', 'chemical'):
        return f'{e[2]} mB {FLUIDS[e[1]]}'
    raise ValueError(e)


def recipe_rows(m, wiki):
    rows = []
    for r in m['recipes']:
        ins = [entry(e, wiki) for e in r['in'] if e[0] != 'energy']
        outs = [entry(e, wiki) for e in r['out']]
        power = next(e[1] for e in r['in'] if e[0] == 'energy')
        secs = r['duration'] / 20
        rows.append(f'| {" + ".join(ins)} | {" + ".join(outs)} | {secs:g} s | {power} FE/t |')
    return rows


def ports(m):
    out = []
    for t in m['traits']:
        if t['type'] == 'item':
            n = t['slots']
            out.append(f'- {n} {"input" if t["io"] == "IN" else "output"} {plural("slot", n)}')
        elif t['type'] in ('fluid', 'chemical'):
            n = t['tanks']
            what = 'tank' if t['type'] == 'fluid' else 'gas tank'
            out.append(f'- {n} {"input" if t["io"] == "IN" else "output"} {plural(what, n)} of {t["capacity"]} mB')
        elif t['type'] == 'energy':
            out.append(f'- FE storage of {t["capacity"]:,} FE'.replace(',', ' '))
    return out


def page(m, wiki):
    name, title, stage = m['name'], m['title'], m['stage']
    w, h, d = len(m['layers'][0][0]), len(m['layers']), len(m['layers'][0])
    link = (lambda i: f'<Item id="{i}" />') if wiki else (lambda i: f'<ItemLink id="{i}" />')
    intro, how = TEXT[name]
    inner = (w - 2) * (h - 2) * (d - 2)
    lines = []
    if wiki:
        position = 20 + (ORDER.index(name) if name in ORDER else 0) if stage == 7 else 20
        lines += ['---', f'title: {title}', f'sidebar_position: {position}', f'since: "{VERSION}"', 'items:',
                  f'  - fabcore:{name}', '---']
    else:
        position = 20 + (ORDER.index(name) if name in ORDER else 0)
        lines += ['---', 'navigation:', f'  parent: stage-{stage}.md', f'  title: {title}', f'  icon: fabcore:{name}',
                  f'  position: {position}', 'item_ids:', f'  - fabcore:{name}', '---', '', f'# {title}']
    lines += ['', intro, '', '## How it works', '', how, '', '## Crafting', '',
              f'<RecipeFor id="{"fabcore:" if wiki else ""}{name}" />', '', '## Building it', '']
    lines += ['<!-- structure scene -->' if not wiki else '<!-- structure scene -->', '']
    rest = (f' The {inner} blocks inside may be anything, also air.' if inner else '')
    lines += [f'The {title} is {w} × {h} × {d} blocks (width × height × depth) of {link(CASING[stage])}.{rest}', '',
              f'Place the controller, {link("fabcore:" + name)}, in the middle of the front bottom row. It forms by '
              'itself.', '', '## Formed', '', '<!-- formed scene -->', '',
              f'Formed, the machine keeps its blocks. The {CASING_NAME[stage]} blocks join into one frame: the '
              'bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in '
              'front shows which machine it is.', '', '## Inputs and outputs', '', *ports(m), '', '## Recipes', '',
              '| Input | Output | Time | Power |', '|---|---|---|---|', *recipe_rows(m, wiki)]
    before, after = NEIGHBOURS[name]
    ref = (lambda n: f'[{TITLES[n]}]({"./" if STAGE[n] == stage else f"../stage-{STAGE[n]}/"}'
                     f'{n.replace("_", "-")}.md)') if wiki else \
        (lambda n: f'[{TITLES[n]}]({n}.md)')
    if before or after:
        lines.append('')
        if before:
            lines.append('Before: ' + ', '.join(ref(n) for n in before))
        if after:
            if before:
                lines[-1] += ' · '
            else:
                lines.append('')
            lines[-1] += 'After: ' + ', '.join(ref(n) for n in after)
    return '\n'.join(lines) + '\n'


def main(repo):
    guide = os.path.join(repo, 'mods', 'fab-core', 'src', 'main', 'resources', 'assets', 'fabcore', 'guides', 'fabcore',
                         'guide', 'machines')
    for m in MACHINES:
        name = m['name']
        path = os.path.join(guide, f'{name}.md')
        text = page(m, False)
        if os.path.exists(path):  # keep the scenes guide_scenes.py put in
            old = open(path, encoding='utf-8').read()
            for marker in ('structure', 'formed'):
                found = re.search(r'<GameScene[^>]*>\s*<ImportStructure src="scenes/' + name + '_' + marker +
                                  r'\.snbt" />\s*</GameScene>', old)
                if found:
                    text = text.replace(f'<!-- {marker} scene -->', found.group(0))
        with open(path, 'w', encoding='utf-8', newline='\n') as f:
            f.write(text)
        wiki_dir = os.path.join(repo, 'apps', 'wiki', 'docs', 'fab-core', f'stage-{m["stage"]}')
        wtext = page(m, True)
        scenes = os.path.join(guide, 'scenes')
        for marker in ('structure', 'formed'):
            snbt = os.path.join(scenes, f'{name}_{marker}.snbt')
            found = re.search(r'<GameScene[^>]*>\s*<ImportStructure src="scenes/' + name + '_' + marker +
                              r'\.snbt" />\s*</GameScene>', text)
            if os.path.exists(snbt) and found:
                os.makedirs(os.path.join(wiki_dir, 'scenes'), exist_ok=True)
                shutil.copy(snbt, os.path.join(wiki_dir, 'scenes', f'{name}_{marker}.snbt'))
                wtext = wtext.replace(f'<!-- {marker} scene -->', found.group(0).replace('src="scenes/',
                                                                                         'src="./scenes/'))
        with open(os.path.join(wiki_dir, name.replace('_', '-') + '.md'), 'w', encoding='utf-8', newline='\n') as f:
            f.write(wtext)
        print(name)


if __name__ == '__main__':
    main(sys.argv[1])
