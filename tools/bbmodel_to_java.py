#!/usr/bin/env python3
"""
Convierte los .bbmodel (formato "Modded Entity" de Blockbench) de
src/main/resources/totopos/modelos/ en la clase Java TotopoMeshes, que contiene
un LayerDefinition por modelo (Minecraft 1.21, mappings de Mojang).

Uso (desde la raíz del proyecto):
    python3 tools/bbmodel_to_java.py

Vuelve a ejecutarlo cada vez que edites un modelo en Blockbench.
Convierte las coordenadas igual que el exportador Java de Blockbench:
  - X invertida, Y medida hacia abajo desde y=24 (en huesos raíz).
  - Rotaciones X/Y invertidas, Z igual, en radianes.
"""
import json
import math
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MODELS = os.path.join(ROOT, "src/main/resources/totopos/modelos")
OUT = os.path.join(ROOT, "src/main/java/com/totopos/funworld/client/model/TotopoMeshes.java")

# archivo .bbmodel -> nombre del método Java
TARGETS = [
    ("totopo.bbmodel", "createTotopoLayer"),
    ("hat_vaquero.bbmodel", "createHatVaqueroLayer"),
    ("hat_mexicano.bbmodel", "createHatMexicanoLayer"),
    ("hat_capitan.bbmodel", "createHatCapitanLayer"),
    ("hat_palomitas.bbmodel", "createHatPalomitasLayer"),
]


def f(v):
    v = round(v, 4) + 0.0  # evita "-0.0"
    return f"{v}F"


def convert(path, method):
    d = json.load(open(path))
    groups = {g["uuid"]: g for g in d.get("groups", [])}
    elements = {e["uuid"]: e for e in d["elements"]}
    tw, th = d["resolution"]["width"], d["resolution"]["height"]
    lines = [
        f"    public static LayerDefinition {method}() {{",
        "        MeshDefinition mesh = new MeshDefinition();",
        "        PartDefinition root = mesh.getRoot();",
    ]

    def walk(node, parent_var, parent_origin):
        g = groups[node["uuid"]]
        name = g["name"]
        o = g["origin"]
        r = g.get("rotation", [0, 0, 0])
        if parent_origin is None:
            off = (-o[0], 24 - o[1], o[2])
        else:
            off = (-(o[0] - parent_origin[0]), -(o[1] - parent_origin[1]), o[2] - parent_origin[2])
        boxes = []
        for child in node.get("children", []):
            if isinstance(child, str) and child in elements:
                e = elements[child]
                if e.get("type", "cube") != "cube" or not e.get("export", True):
                    continue
                fr, to = e["from"], e["to"]
                x = o[0] - to[0]
                y = -(to[1] - o[1])
                z = fr[2] - o[2]
                size = (to[0] - fr[0], to[1] - fr[1], to[2] - fr[2])
                u, v = e.get("uv_offset", [0, 0])
                inflate = e.get("inflate", 0) or 0
                mirror = ".mirror()" if e.get("mirror_uv") else ""
                boxes.append(
                    f".texOffs({int(u)}, {int(v)}){mirror}.addBox({f(x)}, {f(y)}, {f(z)}, "
                    f"{f(size[0])}, {f(size[1])}, {f(size[2])}, new CubeDeformation({f(inflate)}))"
                )
        cubes = "CubeListBuilder.create()" + "".join(boxes)
        if any(abs(a) > 1e-6 for a in r):
            pose = (f"PartPose.offsetAndRotation({f(off[0])}, {f(off[1])}, {f(off[2])}, "
                    f"{f(-math.radians(r[0]))}, {f(-math.radians(r[1]))}, {f(math.radians(r[2]))})")
        else:
            pose = f"PartPose.offset({f(off[0])}, {f(off[1])}, {f(off[2])})"
        var = name
        lines.append(f"        PartDefinition {var} = {parent_var}.addOrReplaceChild(\"{name}\", {cubes}, {pose});")
        for child in node.get("children", []):
            if isinstance(child, dict):
                walk(child, var, o)

    for node in d["outliner"]:
        if isinstance(node, dict):
            walk(node, "root", None)
    lines.append(f"        return LayerDefinition.create(mesh, {tw}, {th});")
    lines.append("    }")
    return lines


def main():
    body = []
    for fname, method in TARGETS:
        body += convert(os.path.join(MODELS, fname), method)
        body.append("")
    src = "\n".join([
        "package com.totopos.funworld.client.model;",
        "",
        "import net.minecraft.client.model.geom.PartPose;",
        "import net.minecraft.client.model.geom.builders.CubeDeformation;",
        "import net.minecraft.client.model.geom.builders.CubeListBuilder;",
        "import net.minecraft.client.model.geom.builders.LayerDefinition;",
        "import net.minecraft.client.model.geom.builders.MeshDefinition;",
        "import net.minecraft.client.model.geom.builders.PartDefinition;",
        "",
        "/**",
        " * GENERADO por tools/bbmodel_to_java.py a partir de src/main/resources/totopos/modelos/*.bbmodel.",
        " * No editar a mano: modifica el modelo en Blockbench y vuelve a ejecutar el script.",
        " */",
        "@SuppressWarnings(\"unused\")",
        "public final class TotopoMeshes {",
        "    private TotopoMeshes() {}",
        "",
        *body,
        "}",
        "",
    ])
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    open(OUT, "w").write(src)
    print("Escrito", os.path.relpath(OUT, ROOT))


if __name__ == "__main__":
    main()
