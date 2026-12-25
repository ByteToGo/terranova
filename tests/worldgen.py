"""Offline resource checks. Minecraft's codecs and mixins still require a game launch."""
import functools
import itertools
import json
import unittest
from pathlib import Path

RES = Path(__file__).resolve().parents[1] / "src/main/resources"
ROOT = RES / "data/terranova/worldgen"


def load(path):
    return json.loads(path.read_text(encoding="utf-8"))


@functools.cache
def resource(kind, name):
    return load(ROOT / kind / (name.removeprefix("terranova:") + ".json"))


PRESET = resource("world_preset", "desert_world")
GEN = PRESET["dimensions"]["minecraft:overworld"]["generator"]
ENTRIES = GEN["biome_source"]["biomes"]
SETTINGS = resource("noise_settings", GEN["settings"])
IDS = {entry["biome"] for entry in ENTRIES}


def values(data):
    if isinstance(data, dict):
        for v in data.values():
            yield from values(v)
    elif isinstance(data, list):
        for v in data:
            yield from values(v)
    else:
        yield data


def sample(node, x, y, fields):
    """Check the terrain formulas with fixed noise samples, independent of Minecraft."""
    if isinstance(node, (float, int)):
        return node
    if isinstance(node, str):
        return sample(resource("density_function", node), x, y, fields)
    def arg(key):
        return sample(node[key], x, y, fields)
    op = node["type"].split(":")[1]
    if op == "noise":
        return fields.get(node["noise"].split("/")[-1], 0)
    if op == "cache":
        return arg("input")
    if op == "slice":
        return sample(node["input"], x, node["coordinate"], fields)
    if op == "domain_warp":
        return sample(node["input"], x + int(arg("offset_x")), y, fields)
    if op == "gradient":
        c = x if node["axis"] == "x" else y
        start = node["from_coordinate"]
        t = (c - start) / (node["to_coordinate"] - start)
        t = t % 1 if node["tiling"] == "repeat" else min(1, max(0, t))
        return node["from_value"] * (1 - t) + node["to_value"] * t
    if op == "abs":
        return abs(arg("input"))
    if op == "lerp":
        a = arg("alpha")
        return (1 - a) * arg("first") + a * arg("second")
    a,b = arg("left"),arg("right")
    return {"mul": a*b, "add": a+b, "sub": a-b, "min": min(a,b), "max": max(a,b)}[op]


class DesertTest(unittest.TestCase):
    def test_profile(self):
        for entry in ENTRIES:
            bounds = entry["parameters"]
            fields = {k: sum(bounds[axis])/2 for k,axis in
                      [("geology","continentalness"), ("exposure","humidity")]}
            heights = []
            for x in (0, 100, 300, 562, 620, 780, 1944, 3600):
                height = sample("terranova:desert/height", x, 0, fields)
                heights.append(height)
                self.assertTrue(35 <= height <= 302)
                density = SETTINGS["noise_router"]["final_density"]
                for y in (-64, 0, height-1, height+1, 319):
                    self.assertAlmostEqual(sample(density, x, y, fields), height-y)
            relief = max(heights)-min(heights)
            if entry["biome"] == "terranova:great_dunes":
                self.assertGreater(relief, 195)
            if entry["biome"] == "terranova:sand_sea":
                self.assertLessEqual(relief, 9)

    def test_isolation(self):
        for path in RES.rglob("*.json"):
            load(path)
        self.assertFalse((RES / "data/minecraft/worldgen/world_preset/normal.json").exists())
        self.assertEqual(GEN["biome_source"]["type"], "minecraft:multi_noise")
        self.assertEqual(GEN["settings"], "terranova:desert")
        for dim in ("the_end", "the_nether"):
            self.assertNotIn("terranova:", str(PRESET["dimensions"]["minecraft:" + dim]))
        tag = load(RES / "data/minecraft/tags/worldgen/world_preset/normal.json")
        self.assertFalse(tag["replace"])
        self.assertIn("terranova:desert_world", tag["values"])

    def test_regions(self):
        self.assertEqual(len(IDS), 14)
        self.assertEqual(len(ENTRIES), 14)
        for a,b in itertools.combinations(ENTRIES, 2):
            def disjoint(axis):
                x,y = a["parameters"][axis], b["parameters"][axis]
                return max(x[0],y[0]) > min(x[1],y[1])
            self.assertTrue(disjoint("continentalness") or disjoint("humidity"), (a,b))
        for locale in ("en_us", "de_de"):
            language = load(RES / "assets/terranova/lang" / (locale + ".json"))
            for name in IDS:
                self.assertTrue(language["biome." + name.replace(":", ".")])

    def test_dry(self):
        self.assertNotIn("aquifers", SETTINGS)
        self.assertEqual(SETTINGS["sea_level"], SETTINGS["noise"]["min_y"])
        for name in IDS:
            biome = resource("biome", name)
            self.assertFalse(biome["has_precipitation"])
            self.assertFalse(biome["carvers"])
            self.assertFalse(any(biome["features"]))

    def test_materials(self):
        seq = resource("material_rule", SETTINGS["material_rule"])["sequence"]
        self.assertEqual(seq[0], "minecraft:bedrock_floor")
        self.assertEqual({rule["if_true"]["biome_is"] for rule in seq[1:-1]}, IDS)
        for rule in seq[1:-1]:
            data = resource("material_rule", rule["then_run"])
            self.assertNotIn("minecraft:water", values(data))
            if rule["if_true"]["biome_is"] in {"terranova:sand_sea","terranova:great_dunes","terranova:deep_desert"}:
                self.assertEqual(data["sequence"][-1]["result_state"], "minecraft:sandstone")
                self.assertNotIn("minecraft:stone", values(data))

    def test_density_graph(self):
        seen = set()
        def visit(name, stack):
            self.assertNotIn(name, stack)
            if name in seen:
                return
            node = resource("density_function", name)
            if node["type"] == "minecraft:noise":
                resource("noise", node["noise"])
            else:
                for child in values(node):
                    if str(child).startswith("terranova:"):
                        visit(child, stack | {name})
            seen.add(name)
        for value in SETTINGS["noise_router"].values():
            if isinstance(value, str):
                visit(value, set())
        self.assertEqual(len(seen), len(list((ROOT / "density_function").rglob("*.json"))))


if __name__ == "__main__":
    unittest.main()
