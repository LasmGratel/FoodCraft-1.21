from __future__ import annotations

import json
from pathlib import Path
from typing import Any

BS_DIR = Path(r"e:\FoodCraft-1.20\src\main\resources\assets\foodcraft\blockstates")
MB_DIR = Path(r"e:\FoodCraft-1.20\src\main\resources\assets\foodcraft\models\block")


def make_box(
    frm: list[float],
    to: list[float],
    tex: str,
    up_uv: list[float] | None = None,
    side_uv: list[float] | None = None,
    rotation: dict[str, Any] | None = None,
    faces_filter: set[str] | None = None,
) -> dict[str, Any]:
    u = up_uv if up_uv is not None else [0, 0, 16, 16]
    s = side_uv if side_uv is not None else [0, 0, 16, 16]
    all_faces = {
        "north": {"uv": s, "texture": tex},
        "east": {"uv": s, "texture": tex},
        "south": {"uv": s, "texture": tex},
        "west": {"uv": s, "texture": tex},
        "up": {"uv": u, "texture": tex},
        "down": {"uv": u, "texture": tex},
    }
    if faces_filter is not None:
        all_faces = {k: v for k, v in all_faces.items() if k in faces_filter}
    box: dict[str, Any] = {"from": frm, "to": to, "faces": all_faces}
    if rotation is not None:
        box["rotation"] = rotation
    return box


def write_model(name: str, textures: dict[str, str], elements: list[dict[str, Any]]) -> None:
    MB_DIR.mkdir(parents=True, exist_ok=True)
    obj = {
        "parent": "block/block",
        "render_type": "minecraft:cutout",
        "textures": textures,
        "elements": elements,
    }
    (MB_DIR / f"{name}.json").write_text(json.dumps(obj, indent=2), encoding="utf-8")


def write_feast_blockstate(name: str, max_servings: int) -> None:
    BS_DIR.mkdir(parents=True, exist_ok=True)
    variants: dict[str, Any] = {}
    facings = [("north", None), ("east", 90), ("south", 180), ("west", 270)]
    for s in range(max_servings + 1):
        for direction, y_rot in facings:
            entry: dict[str, Any] = {"model": f"foodcraft:block/{name}_stage{s}"}
            if y_rot is not None:
                entry["y"] = y_rot
            variants[f"facing={direction},servings={s}"] = entry
    (BS_DIR / f"{name}.json").write_text(json.dumps({"variants": variants}, indent=2), encoding="utf-8")


def porcelain_plate_elements() -> list[dict[str, Any]]:
    """Sculpted blue-and-white porcelain plate with foot ring and flared rim (zero overlapping geometry)."""
    elems: list[dict[str, Any]] = []
    # Foot ring
    elems.append(make_box([3.5, 0.0, 3.5], [12.5, 0.5, 12.5], "#plate", [3, 3, 13, 13], [3, 14, 13, 16]))
    # Main flat plate bed
    elems.append(make_box([2.0, 0.5, 2.0], [14.0, 1.1, 14.0], "#plate", [0, 0, 16, 16], [0, 0, 16, 2]))
    # 4 non-overlapping flared rim edges
    elems.append(make_box([3.0, 1.1, 1.5], [13.0, 1.85, 2.5], "#plate", [2, 0, 14, 2], [2, 0, 14, 2]))
    elems.append(make_box([3.0, 1.1, 13.5], [13.0, 1.85, 14.5], "#plate", [2, 14, 14, 16], [2, 0, 14, 2]))
    elems.append(make_box([1.5, 1.1, 3.0], [2.5, 1.85, 13.0], "#plate", [0, 2, 2, 14], [0, 0, 12, 2]))
    elems.append(make_box([13.5, 1.1, 3.0], [14.5, 1.85, 13.0], "#plate", [14, 2, 16, 14], [0, 0, 12, 2]))
    # 4 chamfer corner rim pieces
    elems.append(make_box([2.0, 1.1, 2.0], [3.0, 1.8, 3.0], "#plate", [0, 0, 2, 2], [0, 0, 2, 2]))
    elems.append(make_box([13.0, 1.1, 2.0], [14.0, 1.8, 3.0], "#plate", [14, 0, 16, 2], [14, 0, 16, 2]))
    elems.append(make_box([2.0, 1.1, 13.0], [3.0, 1.8, 14.0], "#plate", [0, 14, 2, 16], [0, 0, 2, 2]))
    elems.append(make_box([13.0, 1.1, 13.0], [14.0, 1.8, 14.0], "#plate", [14, 14, 16, 16], [14, 0, 16, 2]))
    return elems


def build_plate_feasts() -> None:
    plate_dishes = {
        "sliced_cold_chicken": "foodcraft:block/feast_sliced_cold_chicken",
        "scallion_chicken": "foodcraft:block/feast_scallion_chicken",
        "chicken_with_chili_sauce": "foodcraft:block/feast_chili_chicken",
        "peppery_chicken": "foodcraft:block/feast_peppery_chicken",
        "braised_pork_feast": "foodcraft:block/feast_braised_pork",
    }

    for dish, food_tex in plate_dishes.items():
        write_feast_blockstate(dish, 4)
        for s in range(5):
            elems = porcelain_plate_elements()
            if s >= 1:
                frac = s / 4.0
                dish_top = round(1.1 + 1.6 * frac, 2)
                elems.append(
                    make_box(
                        [2.8, 1.1, 2.8],
                        [13.2, dish_top, 13.2],
                        "#food",
                        [0, 0, 16, 16],
                        [0, 0, 16, 4 * s],
                    )
                )
            write_model(
                f"{dish}_stage{s}",
                {"particle": food_tex, "plate": "foodcraft:block/feast_porcelain_plate", "food": food_tex},
                elems,
            )


def build_basin_feasts() -> None:
    basin_dishes = {
        "boiled_fish_with_pickled_cabbage": "foodcraft:block/feast_pickled_cabbage_fish",
        "spicy_fish": "foodcraft:block/feast_spicy_fish",
        "boiled_beef": "foodcraft:block/feast_boiled_beef",
    }

    for dish, food_tex in basin_dishes.items():
        write_feast_blockstate(dish, 4)
        for s in range(5):
            elems: list[dict[str, Any]] = []
            # Foot & base
            elems.append(make_box([3.2, 0.0, 3.2], [12.8, 0.7, 12.8], "#basin", [2, 2, 14, 14], [2, 13, 14, 16]))
            elems.append(make_box([2.2, 0.7, 2.2], [13.8, 1.3, 13.8], "#basin", [0, 0, 16, 16], [0, 10, 16, 14]))
            # Walls (non-overlapping)
            elems.append(make_box([2.2, 1.3, 2.2], [13.8, 5.1, 3.2], "#basin", [0, 0, 16, 2], [0, 2, 16, 12]))
            elems.append(make_box([2.2, 1.3, 12.8], [13.8, 5.1, 13.8], "#basin", [0, 14, 16, 16], [0, 2, 16, 12]))
            elems.append(make_box([2.2, 1.3, 3.2], [3.2, 5.1, 12.8], "#basin", [0, 2, 2, 14], [2, 2, 14, 12]))
            elems.append(make_box([12.8, 1.3, 3.2], [13.8, 5.1, 12.8], "#basin", [14, 2, 16, 14], [2, 2, 14, 12]))
            # Flared thickened rim
            elems.append(make_box([1.7, 5.1, 1.7], [14.3, 5.75, 3.0], "#basin", [0, 0, 16, 2], [0, 0, 16, 2]))
            elems.append(make_box([1.7, 5.1, 13.0], [14.3, 5.75, 14.3], "#basin", [0, 14, 16, 16], [0, 0, 16, 2]))
            elems.append(make_box([1.7, 5.1, 3.0], [3.0, 5.75, 13.0], "#basin", [0, 2, 2, 14], [0, 0, 14, 2]))
            elems.append(make_box([13.0, 5.1, 3.0], [14.3, 5.75, 13.0], "#basin", [14, 2, 16, 14], [0, 0, 14, 2]))
            # Side handles
            elems.append(make_box([0.8, 3.6, 6.2], [2.2, 4.7, 9.8], "#basin", [1, 5, 4, 11], [1, 3, 4, 6]))
            elems.append(make_box([13.8, 3.6, 6.2], [15.2, 4.7, 9.8], "#basin", [12, 5, 15, 11], [12, 3, 15, 6]))

            if s >= 1:
                frac = s / 4.0
                top_h = round(1.3 + 3.6 * frac, 2)
                elems.append(
                    make_box(
                        [3.2, 1.3, 3.2],
                        [12.8, top_h, 12.8],
                        "#food",
                        [0, 0, 16, 16],
                        [0, 0, 16, 4 * s],
                    )
                )
            write_model(
                f"{dish}_stage{s}",
                {"particle": food_tex, "basin": "foodcraft:block/feast_basin", "food": food_tex},
                elems,
            )


def build_clay_soup_pot() -> None:
    write_feast_blockstate("mushroom_chicken_soup", 4)
    food_tex = "foodcraft:block/feast_mushroom_chicken_soup"

    for s in range(5):
        elems: list[dict[str, Any]] = []
        elems.append(make_box([3.5, 0.0, 3.5], [12.5, 0.8, 12.5], "#pot", [2, 2, 14, 14], [2, 12, 14, 16]))
        elems.append(make_box([2.2, 0.8, 2.2], [13.8, 5.3, 3.3], "#pot", [0, 0, 16, 2], [0, 2, 16, 12]))
        elems.append(make_box([2.2, 0.8, 12.7], [13.8, 5.3, 13.8], "#pot", [0, 14, 16, 16], [0, 2, 16, 12]))
        elems.append(make_box([2.2, 0.8, 3.3], [3.3, 5.3, 12.7], "#pot", [0, 2, 2, 14], [2, 2, 14, 12]))
        elems.append(make_box([12.7, 0.8, 3.3], [13.8, 5.3, 12.7], "#pot", [14, 2, 16, 14], [2, 2, 14, 12]))
        # Collar lip
        elems.append(make_box([2.6, 5.3, 2.6], [13.4, 6.2, 3.5], "#pot", [1, 1, 15, 3], [1, 0, 15, 2]))
        elems.append(make_box([2.6, 5.3, 12.5], [13.4, 6.2, 13.4], "#pot", [1, 13, 15, 15], [1, 0, 15, 2]))
        elems.append(make_box([2.6, 5.3, 3.5], [3.5, 6.2, 12.5], "#pot", [1, 3, 3, 13], [1, 0, 13, 2]))
        elems.append(make_box([12.5, 5.3, 3.5], [13.4, 6.2, 12.5], "#pot", [13, 3, 15, 13], [1, 0, 13, 2]))
        # Ear handles
        elems.append(make_box([0.9, 3.9, 5.8], [2.2, 5.2, 10.2], "#pot", [1, 5, 4, 11], [1, 3, 4, 6]))
        elems.append(make_box([13.8, 3.9, 5.8], [15.1, 5.2, 10.2], "#pot", [12, 5, 15, 11], [12, 3, 15, 6]))

        if s >= 1:
            frac = s / 4.0
            top_h = round(0.8 + 4.4 * frac, 2)
            elems.append(
                make_box(
                    [3.3, 0.8, 3.3],
                    [12.7, top_h, 12.7],
                    "#food",
                    [0, 0, 16, 16],
                    [0, 0, 16, 4 * s],
                )
            )
        write_model(
            f"mushroom_chicken_soup_stage{s}",
            {"particle": food_tex, "pot": "foodcraft:block/feast_clay_pot", "food": food_tex},
            elems,
        )


def build_steamed_fish() -> None:
    write_feast_blockstate("steamed_fish", 4)
    for s in range(5):
        elems: list[dict[str, Any]] = []
        # Oval porcelain plate
        elems.append(make_box([2.5, 0.0, 4.0], [13.5, 0.5, 12.0], "#plate", [2, 3, 14, 13], [2, 14, 14, 16]))
        elems.append(make_box([1.0, 0.5, 3.0], [15.0, 1.1, 13.0], "#plate", [0, 0, 16, 16], [0, 0, 16, 2]))
        elems.append(make_box([2.0, 1.1, 2.5], [14.0, 1.85, 3.5], "#plate", [1, 0, 15, 2], [1, 0, 15, 2]))
        elems.append(make_box([2.0, 1.1, 12.5], [14.0, 1.85, 13.5], "#plate", [1, 14, 15, 16], [1, 0, 15, 2]))
        elems.append(make_box([0.6, 1.1, 3.5], [1.6, 1.85, 12.5], "#plate", [0, 2, 2, 14], [0, 0, 12, 2]))
        elems.append(make_box([14.4, 1.1, 3.5], [15.4, 1.85, 12.5], "#plate", [14, 2, 16, 14], [0, 0, 12, 2]))

        if s <= 2:
            # Cutout fish skeleton layer resting flat on the plate (strictly below s>=1 fish torsos)
            elems.append(
                make_box(
                    [1.5, 1.11, 5.2],
                    [14.5, 1.16, 10.8],
                    "#bone",
                    up_uv=[1.5, 5.2, 14.5, 10.8],
                    faces_filter={"up", "down"},
                )
            )

        if s >= 1:
            frac = s / 4.0
            # Whole arched fish lowered by 1/4 height per serving
            segments = [
                ([2.1, 1.1, 6.4], 1.15, 9.6, [2.1, 6.4, 4.8, 9.6], [4.5, 7.0, 6.5, 9.0], [1.2, 4.8, 4.5, 11.5]),
                ([4.8, 1.1, 5.8], 1.75, 10.2, [4.8, 5.8, 8.0, 10.2], [5.5, 6.5, 8.0, 9.5], [4.8, 8.0, 4.5, 11.5]),
                ([8.0, 1.1, 5.8], 1.65, 10.2, [8.0, 5.8, 11.2, 10.2], [8.0, 6.5, 10.5, 9.5], [8.0, 11.2, 4.5, 11.5]),
                ([11.2, 1.1, 6.8], 0.90, 9.2, [11.2, 6.8, 13.2, 9.2], [9.5, 7.0, 11.5, 9.0], [11.2, 14.8, 4.5, 11.5]),
            ]
            for f_xyz, base_h, z1, u_uv, s_uv, cut_xz in segments:
                seg_top = round(1.1 + base_h * frac, 2)
                x0 = f_xyz[0]
                x1 = u_uv[2]
                elems.append(make_box([x0, 1.1, f_xyz[2]], [x1, seg_top, z1], "#fish", u_uv, s_uv))
                cut_bot = round(seg_top + 0.01, 2)
                cut_top = round(seg_top + 0.06, 2)
                cx0, cx1, cz0, cz1 = cut_xz
                elems.append(
                    make_box(
                        [cx0, cut_bot, cz0],
                        [cx1, cut_top, cz1],
                        "#fish",
                        [cx0, cz0, cx1, cz1],
                        faces_filter={"up", "down"},
                    )
                )

        write_model(
            f"steamed_fish_stage{s}",
            {
                "particle": "foodcraft:block/feast_steamed_fish",
                "plate": "foodcraft:block/feast_porcelain_plate",
                "fish": "foodcraft:block/feast_steamed_fish",
                "bone": "foodcraft:block/feast_fishbone",
            },
            elems,
        )


def build_dumpling_platter() -> None:
    write_feast_blockstate("dumpling_platter", 6)
    dumpling_specs = [
        (4.5, 4.5, 22.5),
        (8.0, 3.9, 0.0),
        (11.5, 4.5, -22.5),
        (4.5, 11.5, -22.5),
        (8.0, 12.1, 0.0),
        (11.5, 11.5, 22.5),
    ]

    for s in range(7):
        elems = porcelain_plate_elements()
        # Hollow center dipping vinegar saucer: 4 small walls + recessed dark sauce pool
        elems.append(make_box([6.4, 1.1, 6.4], [9.6, 1.95, 6.9], "#plate", [2, 2, 14, 4], [2, 0, 14, 2]))
        elems.append(make_box([6.4, 1.1, 9.1], [9.6, 1.95, 9.6], "#plate", [2, 12, 14, 14], [2, 0, 14, 2]))
        elems.append(make_box([6.4, 1.1, 6.9], [6.9, 1.95, 9.1], "#plate", [2, 4, 4, 12], [2, 0, 10, 2]))
        elems.append(make_box([9.1, 1.1, 6.9], [9.6, 1.95, 9.1], "#plate", [12, 4, 14, 12], [2, 0, 10, 2]))
        elems.append(make_box([6.9, 1.1, 6.9], [9.1, 1.65, 9.1], "#saucer", [4, 4, 12, 12], [4, 4, 12, 12]))

        for d in range(s):
            cx, cz, ang = dumpling_specs[d]
            rot = {"origin": [cx, 1.1, cz], "axis": "y", "angle": ang} if ang != 0.0 else None
            # Plump dumpling base + narrower pleated crescent ridge
            elems.append(make_box([cx - 1.35, 1.1, cz - 0.85], [cx + 1.35, 2.25, cz + 0.85], "#dumpling", [2, 2, 14, 14], [2, 6, 14, 14], rotation=rot))
            elems.append(make_box([cx - 1.15, 2.25, cz - 0.35], [cx + 1.15, 2.8, cz + 0.35], "#dumpling", [4, 4, 12, 10], [4, 4, 12, 8], rotation=rot))

        write_model(
            f"dumpling_platter_stage{s}",
            {
                "particle": "foodcraft:block/feast_dumpling",
                "plate": "foodcraft:block/feast_porcelain_plate",
                "saucer": "foodcraft:block/feast_basin",
                "dumpling": "foodcraft:block/feast_dumpling",
            },
            elems,
        )


def _pizza_top_uv(x0: float, z0: float, x1: float, z1: float) -> list[float]:
    # feast_pizza_top.png opaque disc spans UV [0.5 .. 15.5] over world [1.0 .. 15.0]
    def m(v: float) -> float:
        return round(0.5 + ((v - 1.0) / 14.0) * 15.0, 2)
    return [m(x0), m(z0), m(x1), m(z1)]


def build_pizza() -> None:
    write_feast_blockstate("pizza", 4)
    # Each quadrant joins seamlessly at x=8.0 and z=8.0, stepped to fit circular arc cleanly
    # Strips defined for NW quadrant [1..8, 1..8], then mirrored for NE/SW/SE
    nw_strips = [
        (1.0, 4.2, 8.0, 8.0),   # wide lower band touching x=1..8, z=4.2..8
        (2.3, 2.2, 8.0, 4.2),   # mid arc band
        (4.2, 1.0, 8.0, 2.2),   # top arc cap
    ]
    nw_crust_rim = [
        (1.0, 4.2, 1.9, 8.0),
        (2.3, 2.2, 3.5, 4.2),
        (4.2, 1.0, 8.0, 1.9),
    ]
    pepperoni_spots = [
        ([5.2, 1.8, 2.4], [6.4, 2.02, 3.6], [5.5, 1.5, 7.0, 3.0]),   # NW
        ([8.6, 1.8, 3.5], [9.8, 2.02, 4.7], [8.0, 3.0, 9.5, 4.5]),   # NE
        ([4.1, 1.8, 9.8], [5.3, 2.02, 11.0], [4.0, 10.0, 5.5, 11.5]), # SW
        ([11.0, 1.8, 8.6], [12.2, 2.02, 9.8], [11.5, 8.0, 13.0, 9.5]), # SE
    ]

    def transform_rect(x0: float, z0: float, x1: float, z1: float, flip_x: bool, flip_z: bool) -> tuple[float, float, float, float]:
        nx0, nx1 = (16.0 - x1, 16.0 - x0) if flip_x else (x0, x1)
        nz0, nz1 = (16.0 - z1, 16.0 - z0) if flip_z else (z0, z1)
        return nx0, nz0, nx1, nz1

    quad_flips = [(False, False), (True, False), (False, True), (True, True)]

    for s in range(5):
        elems: list[dict[str, Any]] = []
        if s == 0:
            # Tiny leftover pizza crumbs in center
            elems.append(make_box([6.6, 0.0, 6.8], [7.6, 0.35, 7.8], "#side", [4, 8, 12, 14], [4, 8, 12, 14]))
            elems.append(make_box([8.2, 0.0, 7.9], [9.1, 0.3, 8.8], "#side", [2, 10, 10, 15], [2, 10, 10, 15]))
        else:
            for q in range(s):
                fx, fz = quad_flips[q]
                for sx0, sz0, sx1, sz1 in nw_strips:
                    x0, z0, x1, z1 = transform_rect(sx0, sz0, sx1, sz1, fx, fz)
                    up_uv = _pizza_top_uv(x0, z0, x1, z1)
                    elems.append(
                        {
                            "from": [x0, 0.0, z0],
                            "to": [x1, 1.8, z1],
                            "faces": {
                                "north": {"uv": [0, 0, 16, 16], "texture": "#side"},
                                "east": {"uv": [0, 0, 16, 16], "texture": "#side"},
                                "south": {"uv": [0, 0, 16, 16], "texture": "#side"},
                                "west": {"uv": [0, 0, 16, 16], "texture": "#side"},
                                "up": {"uv": up_uv, "texture": "#top"},
                                "down": {"uv": [0, 10, 16, 16], "texture": "#side"},
                            },
                        }
                    )
                for cx0, cz0, cx1, cz1 in nw_crust_rim:
                    x0, z0, x1, z1 = transform_rect(cx0, cz0, cx1, cz1, fx, fz)
                    up_uv = _pizza_top_uv(x0, z0, x1, z1)
                    elems.append(
                        {
                            "from": [x0, 1.8, z0],
                            "to": [x1, 2.15, z1],
                            "faces": {
                                "north": {"uv": [0, 7, 16, 15], "texture": "#side"},
                                "east": {"uv": [0, 7, 16, 15], "texture": "#side"},
                                "south": {"uv": [0, 7, 16, 15], "texture": "#side"},
                                "west": {"uv": [0, 7, 16, 15], "texture": "#side"},
                                "up": {"uv": up_uv, "texture": "#top"},
                            },
                        }
                    )
                pf, pt, puv = pepperoni_spots[q]
                elems.append(make_box(pf, pt, "#top", puv, puv))

        write_model(
            f"pizza_stage{s}",
            {
                "particle": "foodcraft:block/feast_pizza_top",
                "top": "foodcraft:block/feast_pizza_top",
                "side": "foodcraft:block/feast_pizza_side",
            },
            elems,
        )


def main() -> None:
    build_plate_feasts()
    build_basin_feasts()
    build_clay_soup_pot()
    build_steamed_fish()
    build_dumpling_platter()
    build_pizza()
    print("Generated all 12 feast blockstates and zero-gap 3D models successfully!")


if __name__ == "__main__":
    main()
