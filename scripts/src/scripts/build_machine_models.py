from __future__ import annotations

import json
from pathlib import Path
from typing import Any
from PIL import Image

BS_DIR = Path(r"e:\FoodCraft-1.20\src\main\resources\assets\foodcraft\blockstates")
MB_DIR = Path(r"e:\FoodCraft-1.20\src\main\resources\assets\foodcraft\models\block")
TEX_DIR = Path(r"e:\FoodCraft-1.20\src\main\resources\assets\foodcraft\textures\block")

DEFAULT_3D_DISPLAY: dict[str, Any] = {
    "gui": {
        "rotation": [30, 225, 0],
        "translation": [0, 0.5, 0],
        "scale": [0.625, 0.625, 0.625],
    },
    "ground": {
        "rotation": [0, 0, 0],
        "translation": [0, 3, 0],
        "scale": [0.25, 0.25, 0.25],
    },
    "fixed": {
        "rotation": [0, 0, 0],
        "translation": [0, 0, 0],
        "scale": [0.5, 0.5, 0.5],
    },
    "thirdperson_righthand": {
        "rotation": [75, 45, 0],
        "translation": [0, 2.5, 0],
        "scale": [0.375, 0.375, 0.375],
    },
    "thirdperson_lefthand": {
        "rotation": [75, 45, 0],
        "translation": [0, 2.5, 0],
        "scale": [0.375, 0.375, 0.375],
    },
    "firstperson_righthand": {
        "rotation": [0, 45, 0],
        "translation": [0, 0, 0],
        "scale": [0.4, 0.4, 0.4],
    },
    "firstperson_lefthand": {
        "rotation": [0, 225, 0],
        "translation": [0, 0, 0],
        "scale": [0.4, 0.4, 0.4],
    },
}

FLAT_UTENSIL_DISPLAY: dict[str, Any] = {
    "thirdperson_righthand": {
        "rotation": [75, 45, 0],
        "translation": [0, 2.5, 1.75],
        "scale": [0.375, 0.375, 0.375],
    },
    "thirdperson_lefthand": {
        "rotation": [75, 45, 0],
        "translation": [0, 2.5, 1.75],
        "scale": [0.375, 0.375, 0.375],
    },
    "firstperson_righthand": {
        "rotation": [0, -45, 0],
        "translation": [0, 2.5, -1.5],
        "scale": [0.4, 0.4, 0.4],
    },
    "firstperson_lefthand": {
        "rotation": [0, 135, 0],
        "translation": [0, 2.5, -1.5],
        "scale": [0.4, 0.4, 0.4],
    },
    "ground": {
        "translation": [0, 3, 0],
        "scale": [0.25, 0.25, 0.25],
    },
    "gui": {
        "rotation": [30, 45, 0],
        "translation": [0, 2.75, 0],
        "scale": [0.625, 0.625, 0.625],
    },
    "fixed": {
        "rotation": [-90, 0, 0],
        "translation": [0, 0, -2.75],
        "scale": [0.5, 0.5, 0.5],
    },
}

PAN_DISPLAY: dict[str, Any] = {
    "thirdperson_righthand": {
        "rotation": [75, 45, 0],
        "translation": [0, 2.5, 0.5],
        "scale": [0.375, 0.375, 0.375],
    },
    "thirdperson_lefthand": {
        "rotation": [75, 45, 0],
        "translation": [0, 2.5, 0.5],
        "scale": [0.375, 0.375, 0.375],
    },
    "firstperson_righthand": {
        "rotation": [0, -45, 0],
        "translation": [0, 2.5, -2.0],
        "scale": [0.4, 0.4, 0.4],
    },
    "firstperson_lefthand": {
        "rotation": [0, 135, 0],
        "translation": [0, 2.5, -2.0],
        "scale": [0.4, 0.4, 0.4],
    },
    "ground": {
        "translation": [0, 3, -0.75],
        "scale": [0.25, 0.25, 0.25],
    },
    "gui": {
        "rotation": [30, 45, 0],
        "translation": [0.5, 2.25, 0],
        "scale": [0.55, 0.55, 0.55],
    },
    "fixed": {
        "rotation": [-90, 0, 0],
        "translation": [0, 0.75, -2.75],
        "scale": [0.5, 0.5, 0.5],
    },
}


def make_box(
    frm: list[float],
    to: list[float],
    tex: str,
    up_uv: list[float] | None = None,
    side_uv: list[float] | None = None,
    face_textures: dict[str, str] | None = None,
    face_uvs: dict[str, list[float]] | None = None,
    faces_filter: set[str] | None = None,
) -> dict[str, Any]:
    u = up_uv if up_uv is not None else [0, 0, 16, 16]
    s = side_uv if side_uv is not None else [0, 0, 16, 16]
    ft = face_textures or {}
    fu = face_uvs or {}
    all_faces = {
        "north": {"uv": fu.get("north", s), "texture": ft.get("north", tex)},
        "east": {"uv": fu.get("east", s), "texture": ft.get("east", tex)},
        "south": {"uv": fu.get("south", s), "texture": ft.get("south", tex)},
        "west": {"uv": fu.get("west", s), "texture": ft.get("west", tex)},
        "up": {"uv": fu.get("up", u), "texture": ft.get("up", tex)},
        "down": {"uv": fu.get("down", u), "texture": ft.get("down", tex)},
    }
    if faces_filter is not None:
        all_faces = {k: v for k, v in all_faces.items() if k in faces_filter}
    return {"from": frm, "to": to, "faces": all_faces}


def write_json(path: Path, data: dict[str, Any]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def write_3d_model(
    name: str,
    textures: dict[str, str],
    elements: list[dict[str, Any]],
    render_type: str | None = None,
    display: dict[str, Any] | None = None,
) -> dict[str, Any]:
    obj: dict[str, Any] = {
        "parent": "block/block",
        "textures": textures,
        "elements": elements,
    }
    if render_type is not None:
        obj["render_type"] = render_type
    if display is not None:
        obj["display"] = display
    write_json(MB_DIR / f"{name}.json", obj)
    return obj


def write_facing_blockstate(name: str, has_lit: bool) -> None:
    facings = [("north", None), ("east", 90), ("south", 180), ("west", 270)]
    variants: dict[str, Any] = {}
    if has_lit:
        for lit_val, model_name in [("false", name), ("true", f"lit_{name}")]:
            for direction, y_rot in facings:
                entry: dict[str, Any] = {"model": f"foodcraft:block/{model_name}"}
                if y_rot is not None:
                    entry["y"] = y_rot
                variants[f"facing={direction},lit={lit_val}"] = entry
    else:
        for direction, y_rot in facings:
            entry = {"model": f"foodcraft:block/{name}"}
            if y_rot is not None:
                entry["y"] = y_rot
            variants[f"facing={direction},lit=false"] = entry
            variants[f"facing={direction},lit=true"] = dict(entry)
    write_json(BS_DIR / f"{name}.json", {"variants": variants})


def build_machine_casing() -> dict[str, dict[str, Any]]:
    model = {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {
            "top": "foodcraft:block/machine_casing_top",
            "bottom": "foodcraft:block/machine_casing_bottom",
            "side": "foodcraft:block/machine_casing_side",
        },
    }
    write_json(MB_DIR / "machine_casing.json", model)
    write_json(
        BS_DIR / "machine_casing.json",
        {"variants": {"": {"model": "foodcraft:block/machine_casing"}}},
    )
    return {"machine_casing": model}


def build_stove() -> dict[str, dict[str, Any]]:
    models: dict[str, dict[str, Any]] = {}
    specs = [
        ("stove", "stove_front_off", "stove_top_off"),
        ("lit_stove", "stove_front_on", "stove_top_on"),
        ("working_stove", "stove_front_on", "stove_top_on"),
    ]
    for model_name, front_tex, top_tex in specs:
        model = {
            "parent": "minecraft:block/orientable_with_bottom",
            "textures": {
                "front": f"foodcraft:block/{front_tex}",
                "top": f"foodcraft:block/{top_tex}",
                "side": "foodcraft:block/stove_side",
                "bottom": "foodcraft:block/stove_brick",
            },
        }
        write_json(MB_DIR / f"{model_name}.json", model)
        models[model_name] = model
    write_facing_blockstate("stove", has_lit=True)
    return models


def build_mill() -> dict[str, dict[str, Any]]:
    models: dict[str, dict[str, Any]] = {}
    specs = [
        ("mill", "mill_front_off", "mill_stone_off"),
        ("lit_mill", "mill_front_on", "mill_stone_on"),
        ("working_mill", "mill_front_on", "mill_stone_on"),
    ]
    for model_name, front_tex, stone_top_tex in specs:
        elems = [
            # Warm wooden cabinet base
            make_box(
                [0.0, 0.0, 0.0],
                [16.0, 11.0, 16.0],
                "#plaster",
                face_textures={
                    "north": "#front",
                    "east": "#plaster",
                    "west": "#plaster",
                    "south": "#wood",
                    "up": "#top",
                    "down": "#bottom",
                },
                face_uvs={
                    "north": [0, 0, 16, 16],
                    "east": [0, 0, 16, 16],
                    "west": [0, 0, 16, 16],
                    "south": [0, 0, 16, 16],
                    "up": [0, 0, 16, 16],
                    "down": [0, 0, 16, 16],
                },
            ),
            # Octagonal stone millstone core
            make_box(
                [2.5, 11.0, 2.5],
                [13.5, 15.0, 13.5],
                "#stone_side",
                up_uv=[2, 2, 14, 14],
                side_uv=[0, 0, 16, 16],
            ),
            # 4 non-overlapping chamfer side slabs for rounded stone cylinder silhouette
            make_box(
                [1.5, 11.0, 4.5],
                [2.5, 15.0, 11.5],
                "#stone_side",
                up_uv=[0, 4, 2, 12],
                side_uv=[2, 0, 14, 16],
            ),
            make_box(
                [13.5, 11.0, 4.5],
                [14.5, 15.0, 11.5],
                "#stone_side",
                up_uv=[14, 4, 16, 12],
                side_uv=[2, 0, 14, 16],
            ),
            make_box(
                [4.5, 11.0, 1.5],
                [11.5, 15.0, 2.5],
                "#stone_side",
                up_uv=[4, 0, 12, 2],
                side_uv=[2, 0, 14, 16],
            ),
            make_box(
                [4.5, 11.0, 13.5],
                [11.5, 15.0, 14.5],
                "#stone_side",
                up_uv=[4, 14, 12, 16],
                side_uv=[2, 0, 14, 16],
            ),
            # Crisp circular grooved stone milltop cutout overlay
            make_box(
                [1.5, 15.02, 1.5],
                [14.5, 15.08, 14.5],
                "#stone_top",
                up_uv=[0, 0, 16, 16],
                faces_filter={"up"},
            ),
            # Wooden turning peg
            make_box(
                [11.6, 15.0, 7.3],
                [12.9, 16.0, 8.7],
                "#handle",
                up_uv=[4, 4, 12, 12],
                side_uv=[2, 2, 14, 14],
            ),
        ]
        textures = {
            "particle": f"foodcraft:block/{front_tex}",
            "front": f"foodcraft:block/{front_tex}",
            "plaster": "foodcraft:block/machine_casing_side",
            "wood": "foodcraft:block/machine_wood_panel",
            "top": "foodcraft:block/machine_casing_top",
            "bottom": "foodcraft:block/machine_casing_bottom",
            "stone_side": "foodcraft:block/mill_stone_side",
            "stone_top": f"foodcraft:block/{stone_top_tex}",
            "handle": "foodcraft:block/wood_handle",
        }
        models[model_name] = write_3d_model(
            model_name, textures, elems, render_type="minecraft:cutout", display=DEFAULT_3D_DISPLAY
        )
    write_facing_blockstate("mill", has_lit=True)
    return models


def build_frying_pan() -> dict[str, dict[str, Any]]:
    models: dict[str, dict[str, Any]] = {}
    specs = [
        ("frying_pan", "frying_pan_front_off", "frying_pan_top_off"),
        ("lit_frying_pan", "frying_pan_front_on", "frying_pan_top_on"),
        ("working_frying_pan", "frying_pan_front_on", "frying_pan_top_on"),
    ]
    for model_name, front_tex, oil_tex in specs:
        elems = [
            # Farmhouse brick & dial base
            make_box(
                [0.0, 0.0, 0.0],
                [16.0, 12.5, 16.0],
                "#side",
                face_textures={
                    "north": "#front",
                    "east": "#dial",
                    "west": "#side",
                    "south": "#side",
                    "up": "#iron",
                    "down": "#brick",
                },
            ),
            # 4 non-overlapping cast-iron upper vat walls
            make_box([0.0, 12.5, 0.0], [16.0, 16.0, 1.5], "#iron", up_uv=[0, 0, 16, 2], side_uv=[0, 0, 16, 4]),
            make_box([0.0, 12.5, 14.5], [16.0, 16.0, 16.0], "#iron", up_uv=[0, 14, 16, 16], side_uv=[0, 0, 16, 4]),
            make_box([0.0, 12.5, 1.5], [1.5, 16.0, 14.5], "#iron", up_uv=[0, 2, 2, 14], side_uv=[0, 0, 14, 4]),
            make_box([14.5, 12.5, 1.5], [16.0, 16.0, 14.5], "#iron", up_uv=[14, 2, 16, 14], side_uv=[0, 0, 14, 4]),
            # Recessed oil & wire fry-basket bed
            make_box(
                [1.5, 12.5, 1.5],
                [14.5, 14.8, 14.5],
                "#oil_top",
                up_uv=[0, 0, 16, 16],
                faces_filter={"up"},
            ),
            # Fry-basket steel support arms + wooden grip bar across rear rim
            make_box([7.3, 14.8, 12.8], [8.7, 15.6, 14.6], "#steel", up_uv=[4, 4, 12, 12], side_uv=[4, 4, 12, 12]),
            make_box([5.6, 15.4, 14.3], [10.4, 16.0, 15.7], "#handle", up_uv=[0, 2, 16, 14], side_uv=[0, 4, 16, 12]),
        ]
        textures = {
            "particle": f"foodcraft:block/{front_tex}",
            "front": f"foodcraft:block/{front_tex}",
            "dial": "foodcraft:block/frying_pan_side_dial",
            "side": "foodcraft:block/stove_side",
            "brick": "foodcraft:block/stove_brick",
            "iron": "foodcraft:block/pan_iron_outer",
            "oil_top": f"foodcraft:block/{oil_tex}",
            "steel": "foodcraft:block/pressure_cooker_steel",
            "handle": "foodcraft:block/wood_handle",
        }
        models[model_name] = write_3d_model(
            model_name, textures, elems, display=DEFAULT_3D_DISPLAY
        )
    write_facing_blockstate("frying_pan", has_lit=True)
    return models


def build_beverage_making() -> dict[str, dict[str, Any]]:
    models: dict[str, dict[str, Any]] = {}
    specs = [
        ("beverage_making", "beverage_front_off"),
        ("lit_beverage_making", "beverage_front_on"),
        ("working_beverage_making", "beverage_front_on"),
    ]
    for model_name, front_tex in specs:
        elems = [
            # Lower farmhouse cabinet base with drawer + drip tray
            make_box(
                [0.0, 0.0, 0.0],
                [16.0, 5.0, 16.0],
                "#wood",
                face_textures={
                    "north": "#drawer",
                    "east": "#wood",
                    "west": "#wood",
                    "south": "#wood",
                    "up": "#drip",
                    "down": "#bottom",
                },
            ),
            # Recessed upper dispenser body (jar window visible inside alcove)
            make_box(
                [0.0, 5.0, 2.5],
                [16.0, 16.0, 16.0],
                "#casing_side",
                face_textures={
                    "north": "#front",
                    "east": "#casing_side",
                    "west": "#casing_side",
                    "south": "#shelf",
                    "up": "#top",
                    "down": "#wood",
                },
            ),
            # Front 3D wooden alcove pillars & top lintel
            make_box([0.0, 5.0, 0.0], [2.0, 16.0, 2.5], "#wood", up_uv=[0, 0, 4, 4], side_uv=[0, 0, 4, 16]),
            make_box([14.0, 5.0, 0.0], [16.0, 16.0, 2.5], "#wood", up_uv=[12, 0, 16, 4], side_uv=[12, 0, 16, 16]),
            make_box([2.0, 14.2, 0.0], [14.0, 16.0, 2.5], "#board_side", up_uv=[0, 0, 16, 4], side_uv=[0, 0, 16, 4]),
            # Protruding brass tap spigot
            make_box([7.3, 6.8, 1.0], [8.7, 7.8, 2.5], "#brass", up_uv=[2, 2, 14, 14], side_uv=[2, 2, 14, 14]),
            make_box([7.5, 6.0, 1.0], [8.5, 6.8, 1.8], "#brass", up_uv=[4, 4, 12, 12], side_uv=[4, 4, 12, 12]),
        ]
        textures = {
            "particle": f"foodcraft:block/{front_tex}",
            "front": f"foodcraft:block/{front_tex}",
            "drawer": "foodcraft:block/machine_wood_panel",
            "drip": "foodcraft:block/beverage_drip_tray",
            "wood": "foodcraft:block/machine_wood_panel",
            "casing_side": "foodcraft:block/machine_casing_side",
            "shelf": "foodcraft:block/machine_casing_side",
            "top": "foodcraft:block/beverage_top",
            "bottom": "foodcraft:block/machine_casing_bottom",
            "board_side": "foodcraft:block/chopping_board_side",
            "brass": "foodcraft:block/barrel_brass",
        }
        models[model_name] = write_3d_model(
            model_name, textures, elems, display=DEFAULT_3D_DISPLAY
        )
    write_facing_blockstate("beverage_making", has_lit=True)
    return models


def build_brew_barrel() -> dict[str, dict[str, Any]]:
    elems = [
        # Lower barrel base
        make_box(
            [1.8, 0.0, 1.8],
            [14.2, 2.0, 14.2],
            "#staves",
            face_textures={"down": "#top_wood"},
            up_uv=[2, 2, 14, 14],
            side_uv=[2, 13, 14, 16],
        ),
        # Main barrel belly (north=front staves with spigot plate, south=festive Fu seal)
        make_box(
            [1.0, 2.0, 1.0],
            [15.0, 13.8, 15.0],
            "#staves",
            face_textures={"north": "#front_staves", "south": "#fu_seal"},
            up_uv=[1, 1, 15, 15],
            side_uv=[0, 2, 16, 14],
        ),
        # Upper shoulder with full 16x16 cedar barrel top + red cork ring
        make_box(
            [1.8, 13.8, 1.8],
            [14.2, 15.4, 14.2],
            "#staves",
            face_textures={"up": "#barrel_top"},
            up_uv=[0, 0, 16, 16],
            side_uv=[2, 0, 14, 3],
        ),
        # 3D raised red-cloth cork bung stopper
        make_box(
            [6.5, 15.4, 6.5],
            [9.5, 16.0, 9.5],
            "#red_bung",
            up_uv=[2, 2, 14, 14],
            side_uv=[2, 2, 14, 14],
        ),
        # 3D brass tap spigot on front (north)
        make_box([7.3, 4.0, 0.0], [8.7, 5.2, 1.0], "#brass", up_uv=[2, 2, 14, 14], side_uv=[2, 2, 14, 14]),
        make_box([7.5, 3.0, 0.0], [8.5, 4.0, 0.7], "#brass", up_uv=[4, 4, 12, 12], side_uv=[4, 4, 12, 12]),
    ]
    textures = {
        "particle": "foodcraft:block/barrel_front_staves",
        "staves": "foodcraft:block/barrel_staves",
        "front_staves": "foodcraft:block/barrel_front_staves",
        "fu_seal": "foodcraft:block/barrel_fu_seal",
        "top_wood": "foodcraft:block/barrel_top_wood",
        "barrel_top": "foodcraft:block/brew_barrel_top",
        "red_bung": "foodcraft:block/pressure_cooker_valve_red",
        "brass": "foodcraft:block/barrel_brass",
    }
    model = write_3d_model(
        "brew_barrel", textures, elems, display=DEFAULT_3D_DISPLAY
    )
    write_facing_blockstate("brew_barrel", has_lit=False)
    return {"brew_barrel": model}


def build_pan() -> dict[str, dict[str, Any]]:
    elems = [
        # Centered enlarged skillet bottom (11x11 centered at (8, 8))
        make_box(
            [2.5, 0.0, 2.5],
            [13.5, 0.9, 13.5],
            "#outer",
            face_textures={"up": "#inner"},
            up_uv=[2, 2, 14, 14],
            side_uv=[2, 10, 14, 16],
        ),
        # 4 non-overlapping flared skillet walls (13x13 outer footprint, wall thickness 1.0)
        make_box(
            [2.5, 0.9, 1.5],
            [13.5, 2.5, 2.5],
            "#outer",
            face_textures={"south": "#inner"},
            up_uv=[2, 0, 14, 2],
            side_uv=[2, 2, 14, 8],
        ),
        make_box(
            [2.5, 0.9, 13.5],
            [13.5, 2.5, 14.5],
            "#outer",
            face_textures={"north": "#inner"},
            up_uv=[2, 14, 14, 16],
            side_uv=[2, 2, 14, 8],
        ),
        make_box(
            [1.5, 0.9, 2.5],
            [2.5, 2.5, 13.5],
            "#outer",
            face_textures={"east": "#inner"},
            up_uv=[0, 2, 2, 14],
            side_uv=[2, 2, 14, 8],
        ),
        make_box(
            [13.5, 0.9, 2.5],
            [14.5, 2.5, 13.5],
            "#outer",
            face_textures={"west": "#inner"},
            up_uv=[14, 2, 16, 14],
            side_uv=[2, 2, 14, 8],
        ),
        # 4 chamfer corner blocks for rounded-square silhouette
        make_box([1.8, 0.9, 1.8], [2.5, 2.45, 2.5], "#outer", up_uv=[0, 0, 2, 2], side_uv=[0, 0, 2, 4]),
        make_box([13.5, 0.9, 1.8], [14.2, 2.45, 2.5], "#outer", up_uv=[14, 0, 16, 2], side_uv=[0, 0, 2, 4]),
        make_box([1.8, 0.9, 13.5], [2.5, 2.45, 14.2], "#outer", up_uv=[0, 14, 2, 16], side_uv=[0, 0, 2, 4]),
        make_box([13.5, 0.9, 13.5], [14.2, 2.45, 14.2], "#outer", up_uv=[14, 14, 16, 16], side_uv=[0, 0, 2, 4]),
        # Extended handle protruding outward past z=16
        make_box([7.2, 1.4, 14.5], [8.8, 2.3, 15.8], "#outer", up_uv=[4, 4, 12, 12], side_uv=[4, 4, 12, 12]),
        make_box([7.0, 1.3, 15.8], [9.0, 2.4, 16.5], "#brass", up_uv=[2, 2, 14, 14], side_uv=[2, 2, 14, 14]),
        make_box([6.9, 1.25, 16.5], [9.1, 2.45, 21.5], "#handle", up_uv=[0, 2, 16, 14], side_uv=[0, 2, 16, 14]),
    ]
    textures = {
        "particle": "foodcraft:block/pan_iron_inner",
        "inner": "foodcraft:block/pan_iron_inner",
        "outer": "foodcraft:block/pan_iron_outer",
        "brass": "foodcraft:block/barrel_brass",
        "handle": "foodcraft:block/wood_handle",
    }
    model = write_3d_model("pan", textures, elems, display=PAN_DISPLAY)
    write_facing_blockstate("pan", has_lit=False)
    return {"pan": model}


def build_pot() -> dict[str, dict[str, Any]]:
    elems = [
        # Hand-forged Chinese wok flat bottom (open top so players stir-fry inside)
        make_box(
            [2.4, 0.0, 2.4],
            [13.6, 1.0, 13.6],
            "#outer",
            face_textures={"up": "#inner"},
            up_uv=[2, 2, 14, 14],
            side_uv=[2, 10, 14, 16],
        ),
        # Lower hollow stepped wok walls (y=1.0..3.6, outer 1.5..14.5, thickness 1.1)
        make_box([1.5, 1.0, 1.5], [14.5, 3.6, 2.6], "#outer", face_textures={"south": "#inner"}, up_uv=[1, 1, 15, 3], side_uv=[1, 6, 15, 12]),
        make_box([1.5, 1.0, 13.4], [14.5, 3.6, 14.5], "#outer", face_textures={"north": "#inner"}, up_uv=[1, 13, 15, 15], side_uv=[1, 6, 15, 12]),
        make_box([1.5, 1.0, 2.6], [2.6, 3.6, 13.4], "#outer", face_textures={"east": "#inner"}, up_uv=[1, 3, 3, 13], side_uv=[2, 6, 14, 12]),
        make_box([13.4, 1.0, 2.6], [14.5, 3.6, 13.4], "#outer", face_textures={"west": "#inner"}, up_uv=[13, 3, 15, 13], side_uv=[2, 6, 14, 12]),
        # Upper flared hollow wok walls (y=3.6..6.8, outer 1.0..15.0, thickness 1.0)
        make_box([1.0, 3.6, 1.0], [15.0, 6.8, 2.0], "#outer", face_textures={"south": "#inner"}, up_uv=[0, 0, 16, 2], side_uv=[0, 0, 16, 6]),
        make_box([1.0, 3.6, 14.0], [15.0, 6.8, 15.0], "#outer", face_textures={"north": "#inner"}, up_uv=[0, 14, 16, 16], side_uv=[0, 0, 16, 6]),
        make_box([1.0, 3.6, 2.0], [2.0, 6.8, 14.0], "#outer", face_textures={"east": "#inner"}, up_uv=[0, 2, 2, 14], side_uv=[1, 0, 15, 6]),
        make_box([14.0, 3.6, 2.0], [15.0, 6.8, 14.0], "#outer", face_textures={"west": "#inner"}, up_uv=[14, 2, 16, 14], side_uv=[1, 0, 15, 6]),
        # Twin Chinese loop ear handles (west x=0..1, east x=15..16)
        make_box([0.4, 5.4, 5.0], [1.0, 6.6, 6.0], "#outer", up_uv=[0, 4, 2, 6], side_uv=[2, 2, 6, 6]),
        make_box([0.4, 5.4, 10.0], [1.0, 6.6, 11.0], "#outer", up_uv=[0, 10, 2, 12], side_uv=[2, 2, 6, 6]),
        make_box([0.0, 5.4, 5.0], [0.4, 6.6, 11.0], "#outer", up_uv=[0, 4, 2, 12], side_uv=[4, 2, 12, 6]),
        make_box([15.0, 5.4, 5.0], [15.6, 6.6, 6.0], "#outer", up_uv=[14, 4, 16, 6], side_uv=[2, 2, 6, 6]),
        make_box([15.0, 5.4, 10.0], [15.6, 6.6, 11.0], "#outer", up_uv=[14, 10, 16, 12], side_uv=[2, 2, 6, 6]),
        make_box([15.6, 5.4, 5.0], [16.0, 6.6, 11.0], "#outer", up_uv=[14, 4, 16, 12], side_uv=[4, 2, 12, 6]),
    ]
    textures = {
        "particle": "foodcraft:block/wok_iron_outer",
        "inner": "foodcraft:block/wok_iron_inner",
        "outer": "foodcraft:block/wok_iron_outer",
    }
    model = write_3d_model("pot", textures, elems, display=DEFAULT_3D_DISPLAY)
    write_facing_blockstate("pot", has_lit=False)
    return {"pot": model}


def build_pressure_cooker() -> dict[str, dict[str, Any]]:
    elems = [
        # Heat-diffuser iron base
        make_box([2.2, 0.0, 2.2], [13.8, 1.0, 13.8], "#base", up_uv=[2, 2, 14, 14], side_uv=[2, 10, 14, 16]),
        # Brushed stainless-steel main body
        make_box([1.5, 1.0, 1.5], [14.5, 11.5, 14.5], "#steel", up_uv=[1, 1, 15, 15], side_uv=[0, 0, 16, 16]),
        # Matte charcoal rubber sealing ring
        make_box([1.2, 11.5, 1.2], [14.8, 12.2, 14.8], "#handle", up_uv=[0, 0, 16, 16], side_uv=[0, 4, 16, 8]),
        # Domed silver steel lid + stepped crown using full 16x16 pressure_cooker_lid on top
        make_box(
            [1.8, 12.2, 1.8],
            [14.2, 13.7, 14.2],
            "#steel",
            face_textures={"up": "#lid_top"},
            up_uv=[0, 0, 16, 16],
            side_uv=[0, 0, 16, 4],
        ),
        make_box(
            [3.0, 13.7, 3.0],
            [13.0, 14.3, 13.0],
            "#steel",
            face_textures={"up": "#lid_top"},
            up_uv=[0, 0, 16, 16],
            side_uv=[2, 0, 14, 3],
        ),
        # Twin heatproof charcoal side ear handles
        make_box([0.0, 9.8, 5.5], [1.5, 11.2, 10.5], "#handle", up_uv=[2, 4, 10, 12], side_uv=[2, 2, 14, 14]),
        make_box([14.5, 9.8, 5.5], [16.0, 11.2, 10.5], "#handle", up_uv=[6, 4, 14, 12], side_uv=[2, 2, 14, 14]),
        # Locking bridge bar + side clamps
        make_box([1.3, 12.2, 7.2], [1.8, 15.0, 8.8], "#handle", up_uv=[2, 2, 14, 14], side_uv=[2, 2, 14, 14]),
        make_box([14.2, 12.2, 7.2], [14.7, 15.0, 8.8], "#handle", up_uv=[2, 2, 14, 14], side_uv=[2, 2, 14, 14]),
        make_box([1.8, 14.3, 7.2], [14.2, 15.0, 8.8], "#handle", up_uv=[0, 4, 16, 12], side_uv=[0, 4, 16, 12]),
        # Central red pressure weight valve + tiny silver safety pin
        make_box([7.1, 14.3, 7.1], [8.9, 16.0, 8.9], "#valve", up_uv=[2, 2, 14, 14], side_uv=[2, 2, 14, 14]),
        make_box([5.0, 14.3, 7.5], [5.8, 15.1, 8.5], "#steel", up_uv=[4, 4, 12, 12], side_uv=[4, 4, 12, 12]),
    ]
    textures = {
        "particle": "foodcraft:block/pressure_cooker_steel",
        "base": "foodcraft:block/pan_iron_outer",
        "steel": "foodcraft:block/pressure_cooker_steel",
        "handle": "foodcraft:block/pressure_cooker_handle",
        "lid_top": "foodcraft:block/pressure_cooker_lid",
        "valve": "foodcraft:block/pressure_cooker_valve_red",
    }
    model = write_3d_model(
        "pressure_cooker",
        textures,
        elems,
        display=DEFAULT_3D_DISPLAY,
    )
    write_facing_blockstate("pressure_cooker", has_lit=False)
    return {"pressure_cooker": model}


def build_chopping_board() -> dict[str, dict[str, Any]]:
    elems = [
        # Subtle recessed underside foot
        make_box([1.2, 0.0, 2.8], [14.8, 0.25, 13.2], "#side", up_uv=[1, 3, 15, 13], side_uv=[1, 10, 15, 16]),
        # Thick honey-oak main board (top at y=1.0 matching ChoppingBoardRenderer items)
        make_box(
            [0.5, 0.25, 2.2],
            [15.5, 1.0, 13.8],
            "#side",
            face_textures={"up": "#top"},
            up_uv=[0, 0, 16, 16],
            side_uv=[0, 4, 16, 12],
        ),
    ]
    textures = {
        "particle": "foodcraft:block/chopping_board_top",
        "top": "foodcraft:block/chopping_board_top",
        "side": "foodcraft:block/chopping_board_side",
    }
    model = write_3d_model(
        "chopping_board",
        textures,
        elems,
        display=FLAT_UTENSIL_DISPLAY,
    )
    write_facing_blockstate("chopping_board", has_lit=False)
    return {"chopping_board": model}


def validate_models(models: dict[str, dict[str, Any]]) -> None:
    errors: list[str] = []
    for name, model in models.items():
        textures = model.get("textures", {})
        for key, ref in textures.items():
            if ref.startswith("foodcraft:block/"):
                tex_name = ref.removeprefix("foodcraft:block/")
                tex_file = TEX_DIR / f"{tex_name}.png"
                if not tex_file.exists():
                    errors.append(f"{name}: missing texture file {tex_file}")
                else:
                    with Image.open(tex_file) as im:
                        if im.size != (16, 16):
                            errors.append(f"{name}: texture {tex_file.name} is {im.size}, expected (16, 16)")
        for idx, elem in enumerate(model.get("elements", [])):
            for coord in elem["from"] + elem["to"]:
                if coord < -16.0 or coord > 32.0:
                    errors.append(f"{name} elem {idx}: coord out of bounds {coord}")
            for face_name, face in elem["faces"].items():
                tex_ref = face["texture"]
                if not tex_ref.startswith("#") or tex_ref[1:] not in textures:
                    errors.append(f"{name} elem {idx} {face_name}: unresolved texture {tex_ref}")
                uv = face["uv"]
                if len(uv) != 4 or any(v < 0 or v > 16 for v in uv):
                    errors.append(f"{name} elem {idx} {face_name}: invalid UV {uv}")
    if errors:
        raise RuntimeError("Model validation failed:\n" + "\n".join(errors))


def main() -> None:
    all_models: dict[str, dict[str, Any]] = {}
    all_models.update(build_machine_casing())
    all_models.update(build_stove())
    all_models.update(build_mill())
    all_models.update(build_frying_pan())
    all_models.update(build_beverage_making())
    all_models.update(build_brew_barrel())
    all_models.update(build_pan())
    all_models.update(build_pot())
    all_models.update(build_pressure_cooker())
    all_models.update(build_chopping_board())
    validate_models(all_models)
    print(f"Generated and validated {len(all_models)} machine block models and 10 blockstates successfully!")


if __name__ == "__main__":
    main()
