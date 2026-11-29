"""
* This file is part of AE2 ME Cable Crossover.
* Copyright (C) 2026 Scurvyez.
*
* SPDX-License-Identifier: LGPL-3.0-or-later
*
* See the LICENSE and COPYING files for license details.
"""

from pathlib import Path
from copy import deepcopy
import json

ROOT = (
        Path(__file__).resolve().parent
        / "src/main/resources/assets/ae2mecablecrossover"
        / "models"
)

BLOCK_ROOT = ROOT / "block/crossover"
ITEM_ROOT = ROOT / "item"

ITEM_ROOT.mkdir(parents=True, exist_ok=True)

DIRECTIONS = {
    "north": (0, 0, -1),
    "south": (0, 0, 1),
    "east": (1, 0, 0),
    "west": (-1, 0, 0),
    "up": (0, 1, 0),
    "down": (0, -1, 0)
}

DIRECTION_NAMES = {
    vector: name
    for name, vector in DIRECTIONS.items()
}

# Minecraft model rotations.
ROTATIONS = (
    (0, 0),  # North
    (0, 90),  # East
    (0, 180),  # South
    (0, 270),  # West
    (90, 0),  # Down
    (270, 0)  # Up
)

# Local U and V directions for unrotated model faces.
FACE_AXES = {
    "north": ((-1, 0, 0), (0, -1, 0)),
    "south": ((1, 0, 0), (0, -1, 0)),
    "east": ((0, 0, -1), (0, -1, 0)),
    "west": ((0, 0, 1), (0, -1, 0)),
    "up": ((1, 0, 0), (0, 0, 1)),
    "down": ((1, 0, 0), (0, 0, -1))
}


def read_json(path):
    return json.loads(
        path.read_text(encoding="utf-8-sig")
    )


def negate(vector):
    return tuple(-v for v in vector)


def rotate_vector(vector, rx, ry):
    x, y, z = vector

    for _ in range(rx // 90):
        y, z = z, -y

    for _ in range(ry // 90):
        x, z = -z, x

    return x, y, z


def rotate_point(point, rx, ry):
    centered = tuple(v - 8 for v in point)

    rotated = rotate_vector(centered, rx, ry)

    return tuple(v + 8 for v in rotated)


def rotated_uv_axes(u, v, rotation):
    for _ in range(rotation // 90):
        u, v = v, negate(u)

    return u, v


def rotate_face(face, data, rx, ry):
    normal = DIRECTIONS[face]

    rotated_normal = rotate_vector(
        normal, rx, ry
    )

    new_face = DIRECTION_NAMES[rotated_normal]

    u, v = FACE_AXES[face]

    u, v = rotated_uv_axes(
        u, v, data.get("rotation", 0)
    )

    target_u = rotate_vector(u, rx, ry)
    target_v = rotate_vector(v, rx, ry)

    result = deepcopy(data)

    # Inventory models use one shared arm tint.
    result["tintindex"] = 1

    # Do not cull inventory faces against world blocks.
    result.pop("cullface", None)

    new_u, new_v = FACE_AXES[new_face]

    for rotation in (0, 90, 180, 270):
        candidate_u, candidate_v = rotated_uv_axes(
            new_u, new_v, rotation
        )

        if (
                candidate_u == target_u
                and candidate_v == target_v
        ):
            if rotation == 0:
                result.pop("rotation", None)
            else:
                result["rotation"] = rotation

            return new_face, result

    raise ValueError(
        f"Could not rotate face: {face}"
    )


def rotate_element(element, rx, ry):
    start = element["from"]
    end = element["to"]

    corners = [
        rotate_point((x, y, z), rx, ry)
        for x in (start[0], end[0])
        for y in (start[1], end[1])
        for z in (start[2], end[2])
    ]

    result = deepcopy(element)

    result["from"] = [
        min(point[i] for point in corners)
        for i in range(3)
    ]

    result["to"] = [
        max(point[i] for point in corners)
        for i in range(3)
    ]

    result["faces"] = dict(
        rotate_face(face, data, rx, ry)
        for face, data in element["faces"].items()
    )

    return result


def generate_item(name, variant):
    core = read_json(
        BLOCK_ROOT / f"{variant}_core.json"
    )

    arm = read_json(
        BLOCK_ROOT / f"{variant}_arm_north.json"
    )

    elements = deepcopy(core["elements"])

    for rx, ry in ROTATIONS:
        for element in arm["elements"]:
            elements.append(
                rotate_element(element, rx, ry)
            )

    model = {
        "parent": "minecraft:block/block",

        "textures": {
            "housing": core["textures"]["housing"],
            "cable": arm["textures"]["cable"],
            "particle": "#housing"
        },

        "elements": elements
    }

    path = ITEM_ROOT / f"{name}.json"

    path.write_text(
        json.dumps(model, indent=4) + "\n",
        encoding="utf-8"
    )

    print(
        f"Generated: {path.name} "
        f"({len(elements)} elements)"
    )


generate_item("me_crossover", "standard")

generate_item("me_dense_crossover", "dense")

print("Inventory model generation complete!")
