"""Read-only inventory of TerraNova source files. Run with Python 3.10+."""
import json
from pathlib import Path
import sys

root = Path(__file__).resolve().parents[2]
resources = root / 'src/main/resources'
wg = resources / 'data/terranova/worldgen'
errors = []

def read(path):
    try:
        return json.loads(path.read_text(encoding='utf-8'))
    except (OSError, ValueError) as exc:
        errors.append(f'{path.relative_to(root)}: {exc}')
        return {}

def show(label, items):
    print(label + ':', ', '.join(sorted(set(items))) or '—')

mod = read(resources / 'fabric.mod.json')
print('Mod:', mod.get('id', '?'))
for key, values in mod.get('entrypoints', {}).items():
    show(key, map(str, values))
for scope in ('main', 'client'):
    base = root / 'src' / scope / 'java'
    show(scope + ' Java', (str(p.relative_to(base)) for p in base.rglob('*.java')))
for folder in sorted(wg.glob('*')):
    if folder.is_dir():
        print(folder.name, len(list(folder.rglob('*.json'))))
preset = read(wg / 'world_preset/desert_world.json')
gen = preset.get('dimensions', {}).get('minecraft:overworld', {}).get('generator', {})
source = gen.get('biome_source', {})
print('Generator:', gen.get('type'), gen.get('settings'), source.get('type'))
ids = source.get('biomes', [])
active = {e['biome'] for e in ids if isinstance(e, dict) and 'biome' in e}
if isinstance(source.get('biome'), str):
    active.add(source['biome'])
local = {'terranova:' + p.relative_to(wg/'biome').with_suffix('').as_posix()
         for p in (wg/'biome').rglob('*.json')}
show('Direct preset references', active)
show('Local definitions without direct reference', local - active)
if not active:
    print('Indirect or unknown source. Inspect the preset manually.')
for key in sorted(active - local):
    if key.startswith('terranova:'):
        errors.append('Missing biome ' + key)
show('Tests', (str(p.relative_to(root)) for p in (root/'tests').rglob('*.py')))
if '--check' in sys.argv:
    for p in resources.rglob('*.json'):
        if p.name != 'fabric.mod.json':
            read(p)
    print('Checked JSON syntax and direct local biome IDs only.')
for error in errors:
    print(error, file=sys.stderr)
sys.exit(int(bool(errors)))
