from __future__ import annotations

from collections import deque
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

FLOW_DIR = Path(r"e:\FoodCraft-1.20\flow_atlases")
BLOCK_DIR = Path(r"e:\FoodCraft-1.20\src\main\resources\assets\foodcraft\textures\block")
SCRATCH_DIR = Path(
    r"C:\Users\lasm_\.gemini\antigravity\brain\27144095-98e8-4834-bdb6-4dedfaf85561\scratch"
)

FULL_BLEED_TILES: dict[tuple[int, int], str] = {
    (0, 0): "feast_porcelain_plate",
    (0, 1): "feast_basin",
    (0, 2): "feast_clay_pot",
    (0, 3): "feast_braised_pork",
    (1, 0): "feast_pickled_cabbage_fish",
    (1, 1): "feast_spicy_fish",
    (1, 2): "feast_boiled_beef",
    (1, 3): "feast_mushroom_chicken_soup",
    (2, 0): "feast_sliced_cold_chicken",
    (2, 1): "feast_scallion_chicken",
    (2, 2): "feast_chili_chicken",
    (2, 3): "feast_peppery_chicken",
    (3, 2): "feast_dumpling",
}

CUTOUT_TILES: dict[tuple[int, int], str] = {
    (3, 0): "feast_steamed_fish",
    (3, 1): "feast_fishbone",
    (3, 3): "feast_pizza_top",
}


def is_primary_magenta(rgb: np.ndarray) -> np.ndarray:
    r = rgb[..., 0].astype(np.int16)
    g = rgb[..., 1].astype(np.int16)
    b = rgb[..., 2].astype(np.int16)
    return (r > 185) & (b > 185) & (g < 90) & ((r - g) > 95) & ((b - g) > 95)


def is_strict_interior_hole(rgb: np.ndarray) -> np.ndarray:
    r = rgb[..., 0].astype(np.int16)
    g = rgb[..., 1].astype(np.int16)
    b = rgb[..., 2].astype(np.int16)
    return (r > 195) & (b > 190) & (g < 85) & ((r - g) > 115) & ((b - g) > 110)


def is_strict_fringe(rgb: np.ndarray) -> np.ndarray:
    r = rgb[..., 0].astype(np.int16)
    g = rgb[..., 1].astype(np.int16)
    b = rgb[..., 2].astype(np.int16)
    return (r > 155) & (b > 145) & (g < 90) & ((r - g) > 70) & ((b - g) > 60)


def compute_bg_mask(cell: np.ndarray) -> np.ndarray:
    h, w, _ = cell.shape
    primary = is_primary_magenta(cell)
    holes = is_strict_interior_hole(cell)
    fringe = is_strict_fringe(cell)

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

    for _ in range(2):
        adj_bg = np.zeros_like(bg)
        adj_bg[1:, :] |= bg[:-1, :]
        adj_bg[:-1, :] |= bg[1:, :]
        adj_bg[:, 1:] |= bg[:, :-1]
        adj_bg[:, :-1] |= bg[:, 1:]
        bg |= fringe & adj_bg & (~bg)

    return bg


def detect_full_cell_grid(cell: np.ndarray, pitch_range: tuple[float, float]) -> tuple[float, float, float]:
    sub = cell.astype(np.float32)
    dx = np.abs(np.diff(sub, axis=1)).sum(axis=(0, 2))
    dy = np.abs(np.diff(sub, axis=0)).sum(axis=(1, 2))

    kernel = np.array([0.5, 1.0, 0.5], dtype=np.float32)
    gx = np.convolve(dx, kernel, mode="same")
    gy = np.convolve(dy, kernel, mode="same")
    gx /= max(float(gx.mean()), 1e-6)
    gy /= max(float(gy.mean()), 1e-6)

    def best_phase(profile: np.ndarray, p: float) -> tuple[float, float]:
        n = len(profile)
        best_score = -1.0
        best_o = 0.0
        steps = max(24, int(round(p * 2)))
        for s in range(steps):
            o = (s / steps) * p
            ks = np.arange(0, int(np.floor((n - 1 - o) / p)) + 1)
            pos = np.round(o + ks * p).astype(int)
            pos = pos[(pos >= 2) & (pos < n - 2)]
            if len(pos) < 4:
                continue
            score = float(profile[pos].mean())
            if score > best_score:
                best_score = score
                best_o = o
        return best_score, best_o

    p_lo, p_hi = pitch_range
    best_total = -1.0
    best_params = (25.6, 0.0, 0.0)
    for p in np.arange(p_lo, p_hi + 0.01, 0.25):
        sx, ox = best_phase(gx, float(p))
        sy, oy = best_phase(gy, float(p))
        if sx + sy > best_total:
            best_total = sx + sy
            best_params = (float(p), ox, oy)
    return best_params


def sample_full_bleed_tile(cell: np.ndarray, pitch_range: tuple[float, float]) -> tuple[np.ndarray, float, int]:
    """Sample a 512x512 full-bleed pixel tile onto its native N x N grid, then fit cleanly to 16x16."""
    h, w, _ = cell.shape
    pitch, ox, oy = detect_full_cell_grid(cell, pitch_range)
    #Snap to clean integer grid size across 512px (usually 16 or 20)
    est_n = int(round(w / pitch))
    est_n = max(16, min(22, est_n))
    step = w / est_n

    native = np.zeros((est_n, est_n, 4), dtype=np.uint8)
    for gy in range(est_n):
        iy0 = int(round((gy + 0.22) * step))
        iy1 = max(iy0 + 1, int(round((gy + 0.78) * step)))
        for gx in range(est_n):
            ix0 = int(round((gx + 0.22) * step))
            ix1 = max(ix0 + 1, int(round((gx + 0.78) * step)))
            patch = cell[iy0:iy1, ix0:ix1].reshape(-1, 3)
            med = np.median(patch, axis=0).round().astype(np.uint8)
            native[gy, gx, :3] = med
            native[gy, gx, 3] = 255

    if est_n == 16:
        return native, step, est_n

    # Balanced symmetrical slice drop from est_n (e.g. 20) -> 16 preserving outer borders & 2x2 balance
    cur = native
    for axis in (1, 0):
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
    return cur, step, est_n


def sample_cutout_32x32(cell: np.ndarray, center_bbox: bool = False) -> np.ndarray:
    """Sample a 512x512 32x32-grid cutout shape on #FF00FF directly onto a crisp 32x32 RGBA canvas."""
    bg = compute_bg_mask(cell)
    fg = ~bg
    out = np.zeros((32, 32, 4), dtype=np.uint8)
    for ty in range(32):
        iy0 = ty * 16 + 4
        iy1 = ty * 16 + 12
        for tx in range(32):
            ix0 = tx * 16 + 4
            ix1 = tx * 16 + 12
            fg_patch = fg[iy0:iy1, ix0:ix1]
            if int(fg_patch.sum()) < fg_patch.size * 0.42:
                continue
            pixels = cell[iy0:iy1, ix0:ix1][fg_patch]
            med = np.median(pixels, axis=0).round().astype(np.uint8)
            out[ty, tx, :3] = med
            out[ty, tx, 3] = 255

    if center_bbox:
        alpha = out[..., 3] > 0
        if alpha.any():
            ys, xs = np.where(alpha)
            crop = out[ys.min() : ys.max() + 1, xs.min() : xs.max() + 1]
            ch, cw, _ = crop.shape
            centered = np.zeros((32, 32, 4), dtype=np.uint8)
            dx = (32 - cw) // 2
            dy = (32 - ch) // 2
            centered[dy : dy + ch, dx : dx + cw] = crop
            out = centered
    return out


def derive_pizza_side(pizza_top: np.ndarray) -> np.ndarray:
    """Build a crisp 16x16 pixel-art pizza slice cross-section matching feast_pizza_top palette."""
    # Extract representative cheese, red sauce, and crust colors directly from pizza_top
    rgb = pizza_top[pizza_top[..., 3] > 0][..., :3]
    # Crust pixels: warm medium golden-brown near outer border
    ys, xs = np.where(pizza_top[..., 3] > 0)
    dist = np.sqrt((xs - 15.5) ** 2 + (ys - 15.5) ** 2)
    outer_rgb = pizza_top[ys[dist >= 12.5], xs[dist >= 12.5], :3]
    inner_rgb = pizza_top[ys[dist < 11.5], xs[dist < 11.5], :3]

    crust_order = outer_rgb[np.argsort(outer_rgb.mean(axis=1))]
    crust_dark = crust_order[max(0, len(crust_order) // 5)]
    crust_mid = crust_order[len(crust_order) // 2]
    crust_light = crust_order[min(len(crust_order) - 1, (len(crust_order) * 4) // 5)]

    cheese_mask = (inner_rgb[:, 0] > 180) & (inner_rgb[:, 1] > 140) & (inner_rgb[:, 2] < 110)
    cheese_pool = inner_rgb[cheese_mask] if cheese_mask.any() else np.array([[242, 200, 65], [225, 175, 45]])
    cheese_light = cheese_pool[np.argmax(cheese_pool.mean(axis=1))]
    cheese_mid = np.median(cheese_pool, axis=0).round().astype(np.uint8)

    sauce_mask = (inner_rgb[:, 0] > 140) & (inner_rgb[:, 1] < 95)
    sauce_pool = inner_rgb[sauce_mask] if sauce_mask.any() else np.array([[185, 42, 32]])
    sauce_mid = np.median(sauce_pool, axis=0).round().astype(np.uint8)
    sauce_dark = np.clip(np.round(sauce_mid * 0.78), 0, 255).astype(np.uint8)

    side = np.zeros((16, 16, 4), dtype=np.uint8)
    side[..., 3] = 255
    for y in range(16):
        for x in range(16):
            if y == 0:
                c = cheese_light if (x % 3 != 1) else cheese_mid
            elif y <= 2:
                # Melted cheese drip wave
                drip = (x in (2, 3, 7, 8, 12, 13)) and y == 2
                c = cheese_mid if (y == 1 or drip) else sauce_mid
            elif y <= 4:
                c = sauce_mid if ((x + y) % 4 != 0) else sauce_dark
            elif y == 5:
                c = crust_light
            elif y == 15:
                c = crust_dark
            else:
                # Porous baked pizza dough pixels
                hval = (x * 7 + y * 13) % 11
                if hval in (0, 5):
                    c = crust_light
                elif hval in (3, 9):
                    c = crust_dark
                else:
                    c = crust_mid
            side[y, x, :3] = c
    return side


def build_contact_sheet(entries: list[tuple[str, np.ndarray]]) -> Path:
    cols = 5
    rows = (len(entries) + cols - 1) // cols
    cell_px = 160
    tile_w, tile_h = 180, 196
    sheet = Image.new("RGBA", (cols * tile_w, rows * tile_h), (26, 26, 30, 255))
    draw = ImageDraw.Draw(sheet)

    chk_px = np.zeros((cell_px, cell_px, 4), dtype=np.uint8)
    sq = 10
    for ty in range(16):
        for tx in range(16):
            c = 50 if (tx + ty) % 2 == 0 else 70
            chk_px[ty * sq : (ty + 1) * sq, tx * sq : (tx + 1) * sq] = [c, c, c, 255]
    chk = Image.fromarray(chk_px, mode="RGBA")

    for idx, (name, arr) in enumerate(entries):
        r = idx // cols
        c = idx % cols
        x0 = c * tile_w + 10
        y0 = r * tile_h + 6
        sheet.paste(chk, (x0, y0))
        zoomed = Image.fromarray(arr, mode="RGBA").resize((cell_px, cell_px), Image.Resampling.NEAREST)
        sheet.alpha_composite(zoomed, (x0, y0))
        draw.text((x0, y0 + cell_px + 4), name[:24], fill=(235, 235, 240, 255))

    out_path = SCRATCH_DIR / "preview_v3_feast_blocks.png"
    out_path.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out_path, format="PNG")
    return out_path


def main() -> None:
    BLOCK_DIR.mkdir(parents=True, exist_ok=True)
    atlas = np.array(Image.open(FLOW_DIR / "v3_atlas_feast_blocks.jpg").convert("RGB"))
    assert atlas.shape[:2] == (2048, 2048), f"Unexpected atlas shape {atlas.shape}"

    entries: list[tuple[str, np.ndarray]] = []
    pizza_top_arr: np.ndarray | None = None

    for r in range(4):
        for c in range(4):
            cell = atlas[r * 512 : (r + 1) * 512, c * 512 : (c + 1) * 512]
            if (r, c) in FULL_BLEED_TILES:
                name = FULL_BLEED_TILES[(r, c)]
                out16, step, est_n = sample_full_bleed_tile(cell, (24.0, 34.0))
                Image.fromarray(out16, mode="RGBA").save(BLOCK_DIR / f"{name}.png", format="PNG")
                entries.append((name, out16))
                print(f"[{r},{c}] -> {name:30s} native={est_n}x{est_n} (step={step:.2f}) -> 16x16")
            elif (r, c) in CUTOUT_TILES:
                name = CUTOUT_TILES[(r, c)]
                out32 = sample_cutout_32x32(cell, center_bbox=(name == "feast_pizza_top"))
                Image.fromarray(out32, mode="RGBA").save(BLOCK_DIR / f"{name}.png", format="PNG")
                entries.append((name, out32))
                if name == "feast_pizza_top":
                    pizza_top_arr = out32
                print(f"[{r},{c}] -> {name:30s} cutout -> 32x32")

    assert pizza_top_arr is not None
    pizza_side = derive_pizza_side(pizza_top_arr)
    Image.fromarray(pizza_side, mode="RGBA").save(BLOCK_DIR / "feast_pizza_side.png", format="PNG")
    entries.append(("feast_pizza_side", pizza_side))
    print("[derived] -> feast_pizza_side               -> 16x16")

    preview = build_contact_sheet(entries)
    print(f"\nSaved 17 feast textures and contact sheet: {preview}")


if __name__ == "__main__":
    main()
