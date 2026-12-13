from __future__ import annotations

from collections import deque
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

FLOW_DIR = Path(r"e:\FoodCraft-1.20\flow_atlases")
BLOCK_DIR = Path(r"e:\FoodCraft-1.20\src\main\resources\assets\foodcraft\textures\block")
SCRATCH_DIR = Path(
    r"C:\Users\lasm_\.gemini\antigravity\brain\3296d27f-a449-48a6-9c0d-9aa3d7b98aa1\scratch"
)
ATLAS_PATH = FLOW_DIR / "Pixel_art_cooking_texture_atlas_3f26ba5b.jpg"

FULL_BLEED_32X32: dict[tuple[int, int], str] = {
    (0, 0): "machine_casing_side",
    (0, 1): "machine_casing_top",
    (0, 2): "machine_casing_bottom",
    (0, 3): "machine_wood_panel",
    (0, 4): "machine_drawer",
    (0, 5): "machine_spice_shelf",
    (0, 6): "machine_bamboo_vent",
    (0, 7): "machine_plaster_side",
    (1, 0): "mill_front_off",
    (1, 1): "mill_front_on",
    (1, 4): "mill_hopper",
    (1, 6): "mill_flour",
    (1, 7): "mill_grain",
    (2, 0): "frying_pan_front_off",
    (2, 1): "frying_pan_front_on",
    (2, 2): "frying_pan_top_off",
    (2, 3): "frying_pan_top_on",
    (2, 6): "frying_pan_side_dial",
    (2, 7): "frying_pan_oil",
    (3, 0): "beverage_front_off",
    (3, 1): "beverage_front_on",
    (3, 2): "beverage_top",
    (3, 4): "beverage_spouts",
    (3, 5): "beverage_drip_tray",
    (4, 0): "stove_front_off",
    (4, 1): "stove_front_on",
    (4, 2): "stove_top_off",
    (4, 3): "stove_top_on",
    (4, 4): "stove_side",
    (4, 5): "stove_brick",
    (4, 6): "stove_firewood",
    (4, 7): "stove_embers",
    (5, 5): "barrel_fu_seal",
    (7, 7): "kitchen_cloth",
}

MARGIN_1_OPAQUE_32X32: dict[tuple[int, int], str] = {
    (7, 1): "chopping_board_top",
    (7, 2): "chopping_board_side",
    (7, 6): "kitchen_roof_tile",
}

CUTOUT_32X32: dict[tuple[int, int], str] = {
    (1, 2): "mill_stone_off",
    (1, 3): "mill_stone_on",
    (5, 2): "barrel_lid_bung",
    (6, 5): "wok_lid_cutout",
    (6, 7): "pressure_cooker_lid_top",
    (7, 3): "cleaver_cutout",
}


def sample_cell_32x32(atlas: np.ndarray, row: int, col: int) -> np.ndarray:
    """Sample a 256x256 atlas cell onto its exact native 32x32 pixel grid using inner 4x4 core medians."""
    cell = atlas[row * 256 : (row + 1) * 256, col * 256 : (col + 1) * 256]
    out = np.zeros((32, 32, 3), dtype=np.uint8)
    for gy in range(32):
        y0 = gy * 8 + 2
        y1 = gy * 8 + 6
        for gx in range(32):
            x0 = gx * 8 + 2
            x1 = gx * 8 + 6
            patch = cell[y0:y1, x0:x1].reshape(-1, 3)
            out[gy, gx] = np.median(patch, axis=0).round().astype(np.uint8)
    return out


def to_opaque_rgba(rgb: np.ndarray) -> np.ndarray:
    rgba = np.zeros((rgb.shape[0], rgb.shape[1], 4), dtype=np.uint8)
    rgba[..., :3] = rgb
    rgba[..., 3] = 255
    return rgba


def remove_white_bg(rgb: np.ndarray) -> np.ndarray:
    """Border-seeded 4-connected BFS flood fill to strip white background while preserving interior highlights."""
    h, w, _ = rgb.shape
    r = rgb[..., 0].astype(np.int16)
    g = rgb[..., 1].astype(np.int16)
    b = rgb[..., 2].astype(np.int16)
    chroma = np.maximum(np.maximum(r, g), b) - np.minimum(np.minimum(r, g), b)

    is_bg_core = (r > 232) & (g > 232) & (b > 232) & (chroma < 24)
    is_bg_fringe = (r > 205) & (g > 205) & (b > 205) & (chroma < 26)

    bg = np.zeros((h, w), dtype=bool)
    q: deque[tuple[int, int]] = deque()

    def seed(y: int, x: int) -> None:
        if not bg[y, x] and is_bg_core[y, x]:
            bg[y, x] = True
            q.append((y, x))

    for x in range(w):
        seed(0, x)
        seed(h - 1, x)
    for y in range(h):
        seed(y, 0)
        seed(y, w - 1)

    while q:
        cy, cx = q.popleft()
        if cx > 0 and not bg[cy, cx - 1] and is_bg_core[cy, cx - 1]:
            bg[cy, cx - 1] = True
            q.append((cy, cx - 1))
        if cx + 1 < w and not bg[cy, cx + 1] and is_bg_core[cy, cx + 1]:
            bg[cy, cx + 1] = True
            q.append((cy, cx + 1))
        if cy > 0 and not bg[cy - 1, cx] and is_bg_core[cy - 1, cx]:
            bg[cy - 1, cx] = True
            q.append((cy - 1, cx))
        if cy + 1 < h and not bg[cy + 1, cx] and is_bg_core[cy + 1, cx]:
            bg[cy + 1, cx] = True
            q.append((cy + 1, cx))

    adj_bg = np.zeros_like(bg)
    adj_bg[1:, :] |= bg[:-1, :]
    adj_bg[:-1, :] |= bg[1:, :]
    adj_bg[:, 1:] |= bg[:, :-1]
    adj_bg[:, :-1] |= bg[:, 1:]
    bg |= is_bg_fringe & adj_bg

    rgba = to_opaque_rgba(rgb)
    rgba[bg, 3] = 0
    return rgba


def resize_nearest_rgba(rgba: np.ndarray, size: tuple[int, int]) -> np.ndarray:
    im = Image.fromarray(rgba, mode="RGBA")
    return np.array(im.resize(size, Image.Resampling.NEAREST))


def crop_resize_opaque(
    rgb: np.ndarray, y0: int, y1: int, x0: int, x1: int, size: tuple[int, int]
) -> np.ndarray:
    patch = to_opaque_rgba(rgb[y0:y1, x0:x1])
    return resize_nearest_rgba(patch, size)


def derive_swatches(cells: dict[tuple[int, int], np.ndarray]) -> dict[str, np.ndarray]:
    """Derive crisp 100%-opaque 3D material swatches strictly from non-white interiors."""
    swatches: dict[str, np.ndarray] = {}

    # 1. Brewing barrel side staves (32x32 opaque from (5,1) excluding rounded white edges)
    barrel_staves = crop_resize_opaque(cells[(5, 1)], 1, 31, 4, 28, (32, 32))
    swatches["barrel_staves"] = barrel_staves

    # 2. Brewing barrel front staves with brass tap spigot composited from (5,0)
    barrel_front = barrel_staves.copy()
    front_src = cells[(5, 0)]
    # Extract brass spigot region from lower-center of (5,0) and map into barrel_front
    spigot_y0, spigot_y1, spigot_x0, spigot_x1 = 19, 27, 13, 19
    spigot_patch = front_src[spigot_y0:spigot_y1, spigot_x0:spigot_x1]
    dest_y0 = 20
    dest_x0 = 16 - (spigot_x1 - spigot_x0) // 2
    barrel_front[
        dest_y0 : dest_y0 + (spigot_y1 - spigot_y0),
        dest_x0 : dest_x0 + (spigot_x1 - spigot_x0),
        :3,
    ] = spigot_patch
    swatches["barrel_front_staves"] = barrel_front

    # 3. Brewing barrel top wood planks (16x16 opaque from (5,3) solid interior)
    swatches["barrel_top_wood"] = crop_resize_opaque(cells[(5, 3)], 7, 25, 7, 25, (16, 16))

    # 4. Warm brass material swatch (16x16 opaque brushed brass from (2,6) brass dial plate border)
    brass_bar = cells[(2, 6)][7:10, 11:21]
    brass_v = np.concatenate([brass_bar, brass_bar[::-1]], axis=0)
    swatches["barrel_brass"] = crop_resize_opaque(
        np.tile(brass_v, (3, 2, 1)), 0, 16, 0, 16, (16, 16)
    )

    # 5. Frying pan inner seasoned iron (16x16 opaque from (6,0) solid interior)
    pan_inner = crop_resize_opaque(cells[(6, 0)], 7, 25, 7, 25, (16, 16))
    swatches["pan_iron_inner"] = pan_inner

    # 6. Frying pan outer forged iron (16x16 slightly darkened seasoned iron)
    pan_outer = pan_inner.copy()
    pan_outer[..., :3] = np.clip(
        np.round(pan_outer[..., :3].astype(np.float32) * 0.80), 0, 255
    ).astype(np.uint8)
    swatches["pan_iron_outer"] = pan_outer

    # 7. Warm oak cookware handle (16x16 opaque from (6,2) solid wooden handle interior)
    handle_strip = cells[(6, 2)][14:18, 6:25]
    handle_v = np.tile(np.concatenate([handle_strip, handle_strip[::-1]], axis=0), (2, 1, 1))
    swatches["wood_handle"] = crop_resize_opaque(handle_v, 0, 16, 0, 19, (16, 16))

    # 8. Chinese wok inner hammered iron (16x16 opaque from (6,3) solid interior)
    swatches["wok_iron_inner"] = crop_resize_opaque(cells[(6, 3)], 6, 26, 6, 26, (16, 16))

    # 9. Chinese wok outer dark seasoned iron (16x16 opaque from (6,4) solid interior)
    swatches["wok_iron_outer"] = crop_resize_opaque(cells[(6, 4)], 6, 26, 6, 26, (16, 16))

    # 10. Pressure cooker brushed stainless steel (16x16 opaque from (6,6) cylinder wall)
    swatches["pressure_cooker_steel"] = crop_resize_opaque(cells[(6, 6)], 14, 30, 5, 27, (16, 16))

    # 11. Pressure cooker charcoal heatproof handle (16x16 opaque from (7,0) matte grip strip)
    pc_strip = cells[(7, 0)][12:20, 10:28]
    pc_v = np.concatenate([pc_strip, pc_strip[::-1]], axis=0)
    swatches["pressure_cooker_handle"] = crop_resize_opaque(pc_v, 0, 16, 0, 18, (16, 16))

    # 12. Pressure cooker red pressure valve cap (16x16 opaque from (6,7) center red valve)
    red_patch = cells[(6, 7)][14:18, 14:19]
    red_v = np.tile(red_patch, (4, 4, 1))[:16, :16]
    swatches["pressure_cooker_valve_red"] = to_opaque_rgba(red_v)

    # 13. Millstone side stone band (16x16 opaque from (1,5) vertical stone rim interior)
    swatches["mill_stone_side"] = crop_resize_opaque(cells[(1, 5)], 17, 26, 4, 28, (16, 16))

    return swatches


def save_texture(name: str, rgba: np.ndarray) -> None:
    Image.fromarray(rgba, mode="RGBA").save(BLOCK_DIR / f"{name}.png", format="PNG")


def build_contact_sheet(entries: list[tuple[str, np.ndarray]]) -> Path:
    cols = 8
    rows = (len(entries) + cols - 1) // cols
    cell_px = 128
    tile_w, tile_h = 152, 164
    sheet = Image.new("RGBA", (cols * tile_w, rows * tile_h), (24, 24, 28, 255))
    draw = ImageDraw.Draw(sheet)

    chk_px = np.zeros((cell_px, cell_px, 4), dtype=np.uint8)
    sq = 8
    for ty in range(16):
        for tx in range(16):
            c = 46 if (tx + ty) % 2 == 0 else 66
            chk_px[ty * sq : (ty + 1) * sq, tx * sq : (tx + 1) * sq] = [c, c, c, 255]
    chk = Image.fromarray(chk_px, mode="RGBA")

    for idx, (name, arr) in enumerate(entries):
        r = idx // cols
        c = idx % cols
        x0 = c * tile_w + 12
        y0 = r * tile_h + 6
        sheet.paste(chk, (x0, y0))
        zoomed = Image.fromarray(arr, mode="RGBA").resize(
            (cell_px, cell_px), Image.Resampling.NEAREST
        )
        sheet.alpha_composite(zoomed, (x0, y0))
        draw.text((x0, y0 + cell_px + 4), name[:22], fill=(235, 235, 240, 255))

    out_path = SCRATCH_DIR / "preview_machine_textures.png"
    out_path.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out_path, format="PNG")
    return out_path


def main() -> None:
    BLOCK_DIR.mkdir(parents=True, exist_ok=True)
    atlas = np.array(Image.open(ATLAS_PATH).convert("RGB"))
    assert atlas.shape[:2] == (2048, 2048), f"Unexpected atlas shape {atlas.shape}"

    cells: dict[tuple[int, int], np.ndarray] = {}
    for r in range(8):
        for c in range(8):
            cells[(r, c)] = sample_cell_32x32(atlas, r, c)

    entries: list[tuple[str, np.ndarray]] = []

    for rc, name in FULL_BLEED_32X32.items():
        if name == "frying_pan_oil":
            rgba = crop_resize_opaque(cells[rc], 5, 27, 5, 27, (32, 32))
        else:
            rgba = to_opaque_rgba(cells[rc])
        save_texture(name, rgba)
        entries.append((name, rgba))

    for rc, name in MARGIN_1_OPAQUE_32X32.items():
        rgba = crop_resize_opaque(cells[rc], 1, 31, 1, 31, (32, 32))
        save_texture(name, rgba)
        entries.append((name, rgba))

    for rc, name in CUTOUT_32X32.items():
        rgba = remove_white_bg(cells[rc])
        save_texture(name, rgba)
        entries.append((name, rgba))

    swatches = derive_swatches(cells)
    for name, rgba in swatches.items():
        save_texture(name, rgba)
        entries.append((name, rgba))

    preview = build_contact_sheet(entries)
    print(f"Saved {len(entries)} machine textures to {BLOCK_DIR}")
    print(f"Contact sheet: {preview}")


if __name__ == "__main__":
    main()
