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
ATLAS_PATH = FLOW_DIR / "Minecraft_kitchen_texture_atlas_4d7e9300.jpg"

FULL_BLEED_20X20: dict[tuple[int, int], str] = {
    (0, 0): "machine_casing_side",
    (0, 1): "machine_casing_top",
    (0, 2): "machine_casing_bottom",
    (0, 3): "mill_front_off",
    (0, 4): "mill_front_on",
    (0, 5): "mill_top_off",
    (1, 0): "mill_top_on",
    (1, 1): "frying_pan_front_off",
    (1, 2): "frying_pan_front_on",
    (1, 3): "frying_pan_top_off",
    (1, 4): "frying_pan_top_on",
    (1, 5): "frying_pan_side_dial",
    (2, 0): "beverage_front_off",
    (2, 1): "beverage_front_on",
    (2, 2): "beverage_top",
    (2, 3): "beverage_drip_tray",
    (2, 4): "stove_front_off",
    (2, 5): "stove_front_on",
    (3, 0): "stove_top_off",
    (3, 1): "stove_top_on",
    (3, 2): "stove_side",
    (3, 3): "stove_brick",
    (3, 4): "barrel_staves",
    (3, 5): "barrel_front_staves",
    (4, 0): "brew_barrel_top",
    (4, 1): "barrel_fu_seal",
    (4, 2): "pan_iron_inner",
    (4, 3): "pan_iron_outer",
    (4, 4): "wood_handle",
    (4, 5): "wok_iron_inner",
    (5, 0): "pressure_cooker_steel",
    (5, 1): "pressure_cooker_lid",
    (5, 3): "chopping_board_top",
    (5, 4): "chopping_board_side",
}

OBSOLETE_32X32_FILES = [
    "machine_drawer.png",
    "machine_spice_shelf.png",
    "machine_bamboo_vent.png",
    "machine_plaster_side.png",
    "mill_hopper.png",
    "mill_flour.png",
    "mill_grain.png",
    "frying_pan_oil.png",
    "beverage_spouts.png",
    "stove_firewood.png",
    "stove_embers.png",
    "barrel_lid_bung.png",
    "wok_lid_cutout.png",
    "pressure_cooker_lid_top.png",
    "kitchen_roof_tile.png",
    "kitchen_cloth.png",
]


def sample_cell_20x20(atlas: np.ndarray, row: int, col: int) -> np.ndarray:
    """Sample a 6x6 cell onto its exact native 20x20 grid using inner core pixel medians."""
    cell_sz = atlas.shape[1] / 6.0
    y0 = int(round(row * cell_sz))
    y1 = int(round((row + 1) * cell_sz))
    x0 = int(round(col * cell_sz))
    x1 = int(round((col + 1) * cell_sz))
    cell = atlas[y0:y1, x0:x1]
    h, w = cell.shape[:2]
    step_y = h / 20.0
    step_x = w / 20.0

    out = np.zeros((20, 20, 4), dtype=np.uint8)
    for gy in range(20):
        iy0 = int(round((gy + 0.25) * step_y))
        iy1 = max(iy0 + 1, int(round((gy + 0.75) * step_y)))
        for gx in range(20):
            ix0 = int(round((gx + 0.25) * step_x))
            ix1 = max(ix0 + 1, int(round((gx + 0.75) * step_x)))
            patch = cell[iy0:iy1, ix0:ix1].reshape(-1, 3)
            out[gy, gx, :3] = np.median(patch, axis=0).round().astype(np.uint8)
            out[gy, gx, 3] = 255
    return out


def reduce_axis_to_16(arr: np.ndarray, axis: int) -> np.ndarray:
    """Symmetrically drop minimum-cost interior slices along `axis` down to 16px, preserving outer borders."""
    cur = arr
    balance = 0
    while cur.shape[axis] > 16:
        length = cur.shape[axis]
        mid = (length - 1) / 2.0
        best_idx = 1
        best_cost = float("inf")
        for i in range(1, length - 1):
            s_prev = np.take(cur, i - 1, axis=axis).astype(np.int32)
            s_curr = np.take(cur, i, axis=axis).astype(np.int32)
            s_next = np.take(cur, i + 1, axis=axis).astype(np.int32)
            diff = min(
                float(np.abs(s_curr - s_prev).sum()),
                float(np.abs(s_curr - s_next).sum()),
            )
            side_penalty = 500.0 if ((balance > 0 and i < mid) or (balance < 0 and i > mid)) else 0.0
            if diff + side_penalty < best_cost:
                best_cost = diff + side_penalty
                best_idx = i
        if best_idx < mid:
            balance += 1
        elif best_idx > mid:
            balance -= 1
        cur = np.delete(cur, best_idx, axis=axis)
    return cur


def reduce_to_16x16(native: np.ndarray) -> np.ndarray:
    cur = reduce_axis_to_16(native, axis=1)
    cur = reduce_axis_to_16(cur, axis=0)
    return cur


def compute_magenta_bg_mask(rgb: np.ndarray) -> np.ndarray:
    h, w, _ = rgb.shape
    r = rgb[..., 0].astype(np.int16)
    g = rgb[..., 1].astype(np.int16)
    b = rgb[..., 2].astype(np.int16)

    primary = (r > 180) & (b > 180) & (g < 95) & ((r - g) > 85) & ((b - g) > 85)
    holes = (r > 190) & (b > 190) & (g < 85) & ((r - g) > 105) & ((b - g) > 105)
    fringe = (r > 145) & (b > 140) & (g < 95) & ((r - g) > 55) & ((b - g) > 50)

    bg = np.zeros((h, w), dtype=bool)
    q: deque[tuple[int, int]] = deque()

    def seed(y: int, x: int) -> None:
        if not bg[y, x]:
            bg[y, x] = True
            q.append((y, x))

    for x in range(w):
        if primary[0, x]:
            seed(0, x)
        if primary[h - 1, x]:
            seed(h - 1, x)
    for y in range(h):
        if primary[y, 0]:
            seed(y, 0)
        if primary[y, w - 1]:
            seed(y, w - 1)

    hy, hx = np.where(holes & (~bg))
    for y, x in zip(hy.tolist(), hx.tolist()):
        seed(y, x)

    while q:
        cy, cx = q.popleft()
        if cx > 0 and not bg[cy, cx - 1] and primary[cy, cx - 1]:
            bg[cy, cx - 1] = True
            q.append((cy, cx - 1))
        if cx + 1 < w and not bg[cy, cx + 1] and primary[cy, cx + 1]:
            bg[cy, cx + 1] = True
            q.append((cy, cx + 1))
        if cy > 0 and not bg[cy - 1, cx] and primary[cy - 1, cx]:
            bg[cy - 1, cx] = True
            q.append((cy - 1, cx))
        if cy + 1 < h and not bg[cy + 1, cx] and primary[cy + 1, cx]:
            bg[cy + 1, cx] = True
            q.append((cy + 1, cx))

    adj_bg = np.zeros_like(bg)
    adj_bg[1:, :] |= bg[:-1, :]
    adj_bg[:-1, :] |= bg[1:, :]
    adj_bg[:, 1:] |= bg[:, :-1]
    adj_bg[:, :-1] |= bg[:, 1:]
    bg |= fringe & adj_bg
    return bg


def extract_cleaver_16x16(cell20: np.ndarray) -> np.ndarray:
    """Strip #FF00FF background from 20x20 cleaver cell and fit cleanly onto 16x16 RGBA."""
    bg = compute_magenta_bg_mask(cell20[..., :3])
    rgba = cell20.copy()
    rgba[bg, 3] = 0
    # Crop foreground bounding box
    ys, xs = np.where(~bg)
    crop = rgba[ys.min() : ys.max() + 1, xs.min() : xs.max() + 1]
    # Symmetrically reduce any axis > 16 using minimum-cost interior slice drop
    if crop.shape[1] > 16:
        crop = reduce_axis_to_16(crop, axis=1)
    if crop.shape[0] > 16:
        crop = reduce_axis_to_16(crop, axis=0)
    out = np.zeros((16, 16, 4), dtype=np.uint8)
    dy = (16 - crop.shape[0]) // 2
    dx = (16 - crop.shape[1]) // 2
    out[dy : dy + crop.shape[0], dx : dx + crop.shape[1]] = crop
    return out


def compute_millstone_corner_mask(mill_top_off_16: np.ndarray) -> np.ndarray:
    """Border-seeded 4-connected BFS over warm brown oak pixels (r - b > 48) around the round millstone."""
    rgb = mill_top_off_16[..., :3].astype(np.int16)
    warm_oak = (rgb[..., 0] - rgb[..., 2]) > 48
    h, w = warm_oak.shape
    corner_bg = np.zeros((h, w), dtype=bool)
    q: deque[tuple[int, int]] = deque()

    def seed(y: int, x: int) -> None:
        if warm_oak[y, x] and not corner_bg[y, x]:
            corner_bg[y, x] = True
            q.append((y, x))

    for x in range(w):
        seed(0, x)
        seed(h - 1, x)
    for y in range(h):
        seed(y, 0)
        seed(y, w - 1)

    while q:
        cy, cx = q.popleft()
        for ny, nx in ((cy - 1, cx), (cy + 1, cx), (cy, cx - 1), (cy, cx + 1)):
            if 0 <= ny < h and 0 <= nx < w and not corner_bg[ny, nx] and warm_oak[ny, nx]:
                corner_bg[ny, nx] = True
                q.append((ny, nx))

    return corner_bg


def derive_16x16_swatches(
    cells20: dict[tuple[int, int], np.ndarray],
    tiles16: dict[str, np.ndarray],
) -> dict[str, np.ndarray]:
    swatches: dict[str, np.ndarray] = {}

    # 1. mill_stone_off & mill_stone_on (16x16 cutouts sharing exact corner mask from mill_top_off)
    corner_mask = compute_millstone_corner_mask(tiles16["mill_top_off"])
    stone_off = tiles16["mill_top_off"].copy()
    stone_off[corner_mask, 3] = 0
    swatches["mill_stone_off"] = stone_off

    stone_on = tiles16["mill_top_on"].copy()
    stone_on[corner_mask, 3] = 0
    swatches["mill_stone_on"] = stone_on

    # 2. mill_stone_side: crisp 16x16 pale-grey horizontal stone rim band with subtle mid-seam
    stone_pixels = stone_off[~corner_mask][..., :3]
    lum = stone_pixels.mean(axis=1)
    order = stone_pixels[np.argsort(lum)]
    c_dark = order[max(0, len(order) // 8)]
    c_mid_dark = order[(len(order) * 3) // 8]
    c_mid = order[(len(order) * 5) // 8]
    c_light = order[min(len(order) - 1, (len(order) * 7) // 8)]

    stone_side = np.zeros((16, 16, 4), dtype=np.uint8)
    stone_side[..., 3] = 255
    for y in range(16):
        for x in range(16):
            if y in (7, 8):
                c = c_dark if (y == 7 and (x % 3 != 0)) else c_mid_dark
            elif y in (0, 15):
                c = c_mid_dark if ((x + y) % 2 == 0) else c_mid
            else:
                hval = (x * 5 + y * 11) % 7
                if hval == 0:
                    c = c_light
                elif hval == 3:
                    c = c_mid_dark
                else:
                    c = c_mid
            stone_side[y, x, :3] = c
    swatches["mill_stone_side"] = stone_side

    # 3. barrel_brass: mirror-tiled 16x16 from clean 6x6 yellow-brass dial center of (1,5)
    brass_core = cells20[(1, 5)][7:13, 7:13]
    brass_mirror = np.concatenate([brass_core, brass_core[:, ::-1]], axis=1)
    brass_mirror = np.concatenate([brass_mirror, brass_mirror[::-1, :]], axis=0)
    swatches["barrel_brass"] = np.tile(brass_mirror, (2, 2, 1))[:16, :16]

    # 4. pressure_cooker_valve_red: mirror-tiled 16x16 from red valve center of (5,1)
    red_core = cells20[(5, 1)][8:11, 8:11]
    red_mirror = np.concatenate([red_core, red_core[:, ::-1]], axis=1)
    red_mirror = np.concatenate([red_mirror, red_mirror[::-1, :]], axis=0)
    swatches["pressure_cooker_valve_red"] = np.tile(red_mirror, (3, 3, 1))[:16, :16]

    # 5. wok_iron_outer: slightly darkened (0.84x) copy of wok_iron_inner (16x16)
    wok_outer = tiles16["wok_iron_inner"].copy()
    wok_outer[..., :3] = np.clip(
        np.round(wok_outer[..., :3].astype(np.float32) * 0.84), 0, 255
    ).astype(np.uint8)
    swatches["wok_iron_outer"] = wok_outer

    # 6. machine_wood_panel: clean 16x16 vertical oak planks from (0,2) middle avoiding brass corners
    oak_mid = tiles16["machine_casing_bottom"][4:12, 4:12]
    swatches["machine_wood_panel"] = np.tile(oak_mid, (2, 2, 1))

    # 7. barrel_top_wood: clean 16x16 vertical cedar planks from (4,1) edges avoiding red diamond
    fu = tiles16["barrel_fu_seal"]
    cedar_strips = np.concatenate([fu[:, 0:4], fu[:, 12:16]], axis=1)
    swatches["barrel_top_wood"] = np.tile(cedar_strips, (1, 2, 1))

    return swatches


def save_texture(name: str, rgba: np.ndarray) -> None:
    assert rgba.shape == (16, 16, 4), f"{name} must be 16x16 RGBA, got {rgba.shape}"
    Image.fromarray(rgba, mode="RGBA").save(BLOCK_DIR / f"{name}.png", format="PNG")


def cleanup_obsolete_textures() -> None:
    removed = 0
    for fname in OBSOLETE_32X32_FILES:
        p = BLOCK_DIR / fname
        if p.exists():
            p.unlink()
            removed += 1
    if removed:
        print(f"Removed {removed} obsolete 32x32 texture(s)")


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

    out_path = SCRATCH_DIR / "preview_machine_textures_16x16.png"
    out_path.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out_path, format="PNG")
    return out_path


def main() -> None:
    BLOCK_DIR.mkdir(parents=True, exist_ok=True)
    cleanup_obsolete_textures()

    atlas = np.array(Image.open(ATLAS_PATH).convert("RGB"))
    assert atlas.shape[:2] == (2048, 2048), f"Unexpected atlas shape {atlas.shape}"

    cells20: dict[tuple[int, int], np.ndarray] = {}
    for r in range(6):
        for c in range(6):
            cells20[(r, c)] = sample_cell_20x20(atlas, r, c)

    tiles16: dict[str, np.ndarray] = {}
    entries: list[tuple[str, np.ndarray]] = []

    for rc, name in FULL_BLEED_20X20.items():
        arr16 = reduce_to_16x16(cells20[rc])
        tiles16[name] = arr16
        save_texture(name, arr16)
        entries.append((name, arr16))

    # (5,2) pressure_cooker_handle: crop cols x=4..20 to skip left lock-latch bleed, reduce y 20->16
    pc_handle_crop = cells20[(5, 2)][:, 4:20]
    pc_handle_16 = reduce_axis_to_16(pc_handle_crop, axis=0)
    tiles16["pressure_cooker_handle"] = pc_handle_16
    save_texture("pressure_cooker_handle", pc_handle_16)
    entries.append(("pressure_cooker_handle", pc_handle_16))

    # (5,5) cleaver_cutout: #FF00FF background stripped onto 16x16 RGBA
    cleaver_16 = extract_cleaver_16x16(cells20[(5, 5)])
    tiles16["cleaver_cutout"] = cleaver_16
    save_texture("cleaver_cutout", cleaver_16)
    entries.append(("cleaver_cutout", cleaver_16))

    swatches = derive_16x16_swatches(cells20, tiles16)
    for name, arr16 in swatches.items():
        save_texture(name, arr16)
        entries.append((name, arr16))

    preview = build_contact_sheet(entries)
    print(f"Saved {len(entries)} native 16x16 machine textures to {BLOCK_DIR}")
    print(f"Contact sheet: {preview}")


if __name__ == "__main__":
    main()
