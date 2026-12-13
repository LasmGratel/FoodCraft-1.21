from __future__ import annotations

from collections import deque
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

FLOW_DIR = Path(r"e:\FoodCraft-1.20\flow_atlases")
ITEM_DIR = Path(r"e:\FoodCraft-1.20\src\main\resources\assets\foodcraft\textures\item")
PREVIEW_PATH = Path(
    r"C:\Users\lasm_\.gemini\antigravity\brain\27144095-98e8-4834-bdb6-4dedfaf85561\scratch\preview_16x16_drinks_liqueurs.png"
)

ATLASES: list[tuple[str, int, tuple[float, float], list[list[str]]]] = [
    (
        "atlas_8_special_drinks.jpg",
        3,
        (27.0, 38.0),
        [
            ["soymilk", "tea", "milk_tea"],
            ["coffee", "hot_chocolate", "chocolate_milk"],
            ["cola", "fanta", "sprite"],
        ],
    ),
    (
        "atlas_9_liqueurs_a.jpg",
        3,
        (27.0, 38.0),
        [
            ["wine", "spirit", "grape_liqueur"],
            ["apple_liqueur", "litchi_liqueur", "peach_liqueur"],
            ["mango_liqueur", "lemon_liqueur", "pomegranate_liqueur"],
        ],
    ),
    (
        "atlas_10_golden_liqueurs_water.jpg",
        2,
        (56.0, 72.0),
        [
            ["golden_grape_liqueur", "golden_apple_liqueur"],
            ["purified_water", "sugar_with_water"],
        ],
    ),
]


def is_primary_magenta(rgb: np.ndarray) -> np.ndarray:
    r = rgb[..., 0].astype(np.int16)
    g = rgb[..., 1].astype(np.int16)
    b = rgb[..., 2].astype(np.int16)
    return (r > 185) & (b > 185) & (g < 90) & ((r - g) > 95) & ((b - g) > 95)


def is_interior_magenta_hole(rgb: np.ndarray) -> np.ndarray:
    r = rgb[..., 0].astype(np.int16)
    g = rgb[..., 1].astype(np.int16)
    b = rgb[..., 2].astype(np.int16)
    return (r > 175) & (b > 165) & (g < 110) & ((r - g) > 85) & ((b - g) > 75)


def is_strict_fringe(rgb: np.ndarray) -> np.ndarray:
    r = rgb[..., 0].astype(np.int16)
    g = rgb[..., 1].astype(np.int16)
    b = rgb[..., 2].astype(np.int16)
    return (r > 150) & (b > 140) & (g < 95) & ((r - g) > 65) & ((b - g) > 55)


def find_cell_cuts(non_mag_mask: np.ndarray, n: int, axis: int) -> list[int]:
    """Find N+1 cut coordinates splitting an atlas cleanly along magenta gutters."""
    length = non_mag_mask.shape[axis]
    # Occupancy orthogonal to split axis
    other_axis = 1 - axis
    occ = non_mag_mask.sum(axis=other_axis)
    cuts = [0]
    for k in range(1, n):
        approx = int(round(k * length / n))
        lo = max(0, approx - 45)
        hi = min(length, approx + 46)
        window = occ[lo:hi]
        min_val = int(window.min())
        best_indices = np.where(window == min_val)[0]
        # Prefer index closest to middle of zero-run
        cut = lo + int(round(float(best_indices.mean())))
        cuts.append(cut)
    cuts.append(length)
    return cuts


def compute_bg_mask(cell: np.ndarray) -> np.ndarray:
    h, w, _ = cell.shape
    primary = is_primary_magenta(cell)
    holes = is_interior_magenta_hole(cell)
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

    # Also seed enclosed pure-magenta holes (mug handles, spirit ribbon, bottle necks)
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

    # 2-pass light exterior fringe removal (keeps hot_chocolate steam where g > 95)
    for _ in range(2):
        adj_bg = np.zeros_like(bg)
        adj_bg[1:, :] |= bg[:-1, :]
        adj_bg[:-1, :] |= bg[1:, :]
        adj_bg[:, 1:] |= bg[:, :-1]
        adj_bg[:, :-1] |= bg[:, 1:]
        bg |= fringe & adj_bg & (~bg)

    return bg


def clean_small_specks(fg: np.ndarray, min_area: int = 20) -> np.ndarray:
    """Remove tiny JPEG dust specks smaller than min_area pixels."""
    h, w = fg.shape
    visited = np.zeros_like(fg)
    cleaned = fg.copy()
    ys, xs = np.where(fg)
    for sy, sx in zip(ys.tolist(), xs.tolist()):
        if visited[sy, sx]:
            continue
        comp: list[tuple[int, int]] = []
        q: deque[tuple[int, int]] = deque([(sy, sx)])
        visited[sy, sx] = True
        while q:
            cy, cx = q.popleft()
            comp.append((cy, cx))
            for ny, nx in ((cy - 1, cx), (cy + 1, cx), (cy, cx - 1), (cy, cx + 1)):
                if 0 <= ny < h and 0 <= nx < w and fg[ny, nx] and not visited[ny, nx]:
                    visited[ny, nx] = True
                    q.append((ny, nx))
        if len(comp) < min_area:
            for cy, cx in comp:
                cleaned[cy, cx] = False
    return cleaned


def detect_texel_grid(
    cell: np.ndarray, fg: np.ndarray, bbox: tuple[int, int, int, int], pitch_range: tuple[float, float]
) -> tuple[float, float, float]:
    """Detect square texel pitch P and grid origins (ox, oy) aligning to pixel-art edges."""
    min_x, min_y, max_x, max_y = bbox
    pad = 12
    x0 = max(0, min_x - pad)
    x1 = min(cell.shape[1], max_x + 1 + pad)
    y0 = max(0, min_y - pad)
    y1 = min(cell.shape[0], max_y + 1 + pad)

    sub = cell[y0:y1, x0:x1].astype(np.float32)
    # 1D gradient profiles (emphasize edges inside and around sprite)
    dx = np.abs(np.diff(sub, axis=1)).sum(axis=(0, 2))
    dy = np.abs(np.diff(sub, axis=0)).sum(axis=(1, 2))

    # Smooth slightly (+/- 1 px) to capture JPEG transition slopes cleanly
    kernel = np.array([0.5, 1.0, 0.5], dtype=np.float32)
    gx = np.convolve(dx, kernel, mode="same")
    gy = np.convolve(dy, kernel, mode="same")

    # Normalize relative to mean
    gx /= max(float(gx.mean()), 1e-6)
    gy /= max(float(gy.mean()), 1e-6)

    def best_phase(profile: np.ndarray, p: float, offset_base: int) -> tuple[float, float]:
        n = len(profile)
        best_score = -1.0
        best_o = 0.0
        # Grid line positions inside profile at o + k*p; phase is modulo p in image coords
        steps = max(20, int(round(p * 2)))
        for s in range(steps):
            o_img = (s / steps) * p
            first_k = int(np.ceil((offset_base - o_img) / p))
            last_k = int(np.floor((offset_base + n - 1 - o_img) / p))
            if last_k <= first_k:
                continue
            ks = np.arange(first_k, last_k + 1)
            pos = np.round(o_img + ks * p - offset_base).astype(int)
            pos = pos[(pos >= 0) & (pos < n)]
            if len(pos) < 4:
                continue
            # Also evaluate foreground transitions along pos
            score = float(profile[pos].mean())
            if score > best_score:
                best_score = score
                best_o = o_img
        return best_score, best_o

    p_lo, p_hi = pitch_range
    candidates = np.arange(p_lo, p_hi + 0.01, 0.25)
    best_total = -1.0
    best_params = ((p_lo + p_hi) * 0.5, float(min_x), float(min_y))

    for p in candidates:
        sx, ox = best_phase(gx, float(p), x0)
        sy, oy = best_phase(gy, float(p), y0)
        total = sx + sy
        if total > best_total:
            best_total = total
            best_params = (float(p), ox, oy)

    return best_params


def sample_native_grid(
    cell: np.ndarray,
    fg: np.ndarray,
    bbox: tuple[int, int, int, int],
    pitch: float,
    ox: float,
    oy: float,
) -> np.ndarray:
    """Sample median foreground RGB from the inner 50% of each native texel."""
    min_x, min_y, max_x, max_y = bbox
    h, w = fg.shape

    kx0 = int(np.floor((min_x - ox) / pitch + 0.15))
    kx1 = int(np.ceil((max_x + 1 - ox) / pitch - 0.15)) - 1
    ky0 = int(np.floor((min_y - oy) / pitch + 0.15))
    ky1 = int(np.ceil((max_y + 1 - oy) / pitch - 0.15)) - 1

    # Ensure no foreground column/row on the edges gets missed
    while kx0 > 0 and (ox + kx0 * pitch) > min_x + pitch * 0.35:
        kx0 -= 1
    while (ox + (kx1 + 1) * pitch) < max_x + 1 - pitch * 0.35:
        kx1 += 1
    while ky0 > 0 and (oy + ky0 * pitch) > min_y + pitch * 0.35:
        ky0 -= 1
    while (oy + (ky1 + 1) * pitch) < max_y + 1 - pitch * 0.35:
        ky1 += 1

    gw = kx1 - kx0 + 1
    gh = ky1 - ky0 + 1
    out = np.zeros((gh, gw, 4), dtype=np.uint8)

    for gy_i, ky in enumerate(range(ky0, ky1 + 1)):
        cy0 = oy + (ky + 0.25) * pitch
        cy1 = oy + (ky + 0.75) * pitch
        iy0 = max(0, int(np.floor(cy0)))
        iy1 = min(h, max(iy0 + 1, int(np.ceil(cy1))))
        for gx_i, kx in enumerate(range(kx0, kx1 + 1)):
            cx0 = ox + (kx + 0.25) * pitch
            cx1 = ox + (kx + 0.75) * pitch
            ix0 = max(0, int(np.floor(cx0)))
            ix1 = min(w, max(ix0 + 1, int(np.ceil(cx1))))

            fg_patch = fg[iy0:iy1, ix0:ix1]
            total = fg_patch.size
            fg_cnt = int(fg_patch.sum())
            if total == 0 or fg_cnt < total * 0.45:
                continue
            pixels = cell[iy0:iy1, ix0:ix1][fg_patch]
            med = np.median(pixels, axis=0).round().astype(np.uint8)
            out[gy_i, gx_i, :3] = med
            out[gy_i, gx_i, 3] = 255

    # Trim empty border rows/cols
    alpha = out[..., 3] > 0
    if alpha.any():
        ys, xs = np.where(alpha)
        out = out[ys.min() : ys.max() + 1, xs.min() : xs.max() + 1]
    return out


def fix_hot_chocolate_steam(sprite: np.ndarray) -> np.ndarray:
    """Replace pinkish #FF00FF-tinted detached steam puffs above hot_chocolate mug with clean warm cream."""
    out = sprite.copy()
    h, w, _ = out.shape
    # Find mug rim (first row with solid brown/dark pixels spanning >= 4 contiguous pixels)
    rim_y = h
    for y in range(h):
        row = out[y]
        fg = row[:, 3] > 0
        if fg.sum() >= 5:
            rim_y = y
            break
    # Any opaque texel strictly above rim_y that looks pink/magenta-tinted becomes soft cream steam
    for y in range(rim_y):
        for x in range(w):
            r, g, b, a = [int(v) for v in out[y, x]]
            if a > 0 and r > 160 and b > 150 and (b - g) > 15 and (r - g) > 15:
                out[y, x] = np.array([235, 220, 214, 255], dtype=np.uint8)
    return out


def _drop_least_important_slices(arr: np.ndarray, target_len: int, axis: int) -> np.ndarray:
    """Reduce length along axis by removing interior slices most similar to an adjacent slice."""
    cur = arr
    balance = 0  # positive = dropped more from first half; negative = more from second half
    while cur.shape[axis] > target_len:
        length = cur.shape[axis]
        mid = (length - 1) / 2.0
        best_idx = 1
        best_cost = float("inf")
        # Only drop interior slices [1 .. length-2] so outer outlines never vanish
        for i in range(1, length - 1):
            s_prev = np.take(cur, i - 1, axis=axis).astype(np.int32)
            s_curr = np.take(cur, i, axis=axis).astype(np.int32)
            s_next = np.take(cur, i + 1, axis=axis).astype(np.int32)
            diff_prev = float(np.abs(s_curr - s_prev).sum())
            diff_next = float(np.abs(s_curr - s_next).sum())
            # Extra penalty if slice i has foreground where BOTH neighbors are transparent (1-px isolated detail!)
            fg_curr = s_curr[..., 3] > 0
            fg_prev = s_prev[..., 3] > 0
            fg_next = s_next[..., 3] > 0
            isolated = int((fg_curr & (~fg_prev) & (~fg_next)).sum())
            # Mildly discourage dropping repeatedly from the same side on symmetrical bottles/mugs
            side_penalty = 0.0
            if axis == 1 and ((balance > 0 and i < mid) or (balance < 0 and i > mid)):
                side_penalty = 600.0
            cost = min(diff_prev, diff_next) + isolated * 2000.0 + side_penalty
            if cost < best_cost:
                best_cost = cost
                best_idx = i
        if best_idx < mid:
            balance += 1
        elif best_idx > mid:
            balance -= 1
        cur = np.delete(cur, best_idx, axis=axis)
    return cur


def fit_to_16x16(native: np.ndarray, max_w: int = 14, max_h: int = 14) -> np.ndarray:
    """Place or fit the native denoised texel grid onto 16x16 RGBA leaving >=1px top/bottom margin."""
    gh, gw, _ = native.shape
    canvas = np.zeros((16, 16, 4), dtype=np.uint8)

    if gw <= max_w and gh <= max_h:
        dx = (16 - gw) // 2
        dy = (16 - gh) // 2
        canvas[dy : dy + gh, dx : dx + gw] = native
        return canvas

    if gw <= max_w and gh == max_h + 1:
        tw, th = gw, max_h
    else:
        scale = min(max_w / gw, max_h / gh)
        raw_w = gw * scale
        tw = max(1, min(max_w, int(round(raw_w))))
        # Keep even-width symmetrical bottles even when close to target width
        if gw % 2 == 0 and gw <= max_w:
            even_cand = int(round(raw_w / 2.0)) * 2
            even_cand = max(2, min(max_w - (max_w % 2), even_cand))
            if abs(even_cand - raw_w) <= 0.55:
                tw = even_cand
        th = max(1, min(max_h, int(round(gh * scale))))

    resized = _drop_least_important_slices(native, tw, axis=1)
    resized = _drop_least_important_slices(resized, th, axis=0)
    dx = (16 - tw) // 2
    dy = (16 - th) // 2
    canvas[dy : dy + th, dx : dx + tw] = resized
    return canvas


def build_contact_sheet(entries: list[tuple[str, np.ndarray]]) -> None:
    cols = 6
    rows = (len(entries) + cols - 1) // cols
    scale = 10  # 160x160 per tile
    tile_w, tile_h = 180, 196
    sheet = Image.new("RGBA", (cols * tile_w, rows * tile_h), (28, 28, 32, 255))
    draw = ImageDraw.Draw(sheet)

    # Prebuild 160x160 checkerboard
    chk = Image.new("RGBA", (16 * scale, 16 * scale))
    chk_px = np.zeros((16 * scale, 16 * scale, 4), dtype=np.uint8)
    for ty in range(16):
        for tx in range(16):
            c = 52 if (tx + ty) % 2 == 0 else 72
            chk_px[ty * scale : (ty + 1) * scale, tx * scale : (tx + 1) * scale] = [c, c, c, 255]
    chk = Image.fromarray(chk_px, mode="RGBA")

    for idx, (name, arr16) in enumerate(entries):
        r = idx // cols
        c = idx % cols
        x0 = c * tile_w + 10
        y0 = r * tile_h + 6
        sheet.paste(chk, (x0, y0))
        zoomed = Image.fromarray(arr16, mode="RGBA").resize((16 * scale, 16 * scale), Image.Resampling.NEAREST)
        sheet.alpha_composite(zoomed, (x0, y0))
        draw.text((x0, y0 + 16 * scale + 4), name, fill=(235, 235, 240, 255))

    PREVIEW_PATH.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(PREVIEW_PATH, format="PNG")


def main() -> None:
    ITEM_DIR.mkdir(parents=True, exist_ok=True)
    preview_entries: list[tuple[str, np.ndarray]] = []

    for filename, grid_n, pitch_range, names in ATLASES:
        src_path = FLOW_DIR / filename
        atlas = np.array(Image.open(src_path).convert("RGB"))
        non_mag = ~is_primary_magenta(atlas)
        y_cuts = find_cell_cuts(non_mag, grid_n, axis=0)
        x_cuts = find_cell_cuts(non_mag, grid_n, axis=1)

        for r in range(grid_n):
            for c in range(grid_n):
                name = names[r][c]
                cell = atlas[y_cuts[r] : y_cuts[r + 1], x_cuts[c] : x_cuts[c + 1]]
                bg = compute_bg_mask(cell)
                fg = clean_small_specks(~bg, min_area=20)
                ys, xs = np.where(fg)
                if len(xs) == 0:
                    raise RuntimeError(f"Empty foreground for {name} in {filename}")
                bbox = (int(xs.min()), int(ys.min()), int(xs.max()), int(ys.max()))
                bw = bbox[2] - bbox[0] + 1
                bh = bbox[3] - bbox[1] + 1

                pitch, ox, oy = detect_texel_grid(cell, fg, bbox, pitch_range)
                native = sample_native_grid(cell, fg, bbox, pitch, ox, oy)
                if name == "hot_chocolate":
                    native = fix_hot_chocolate_steam(native)
                out16 = fit_to_16x16(native)
                assert out16[0, :, 3].max() == 0 and out16[15, :, 3].max() == 0, (
                    f"{name} missing >=1px top/bottom transparent margin"
                )

                out_path = ITEM_DIR / f"{name}.png"
                Image.fromarray(out16, mode="RGBA").save(out_path, format="PNG")
                preview_entries.append((name, out16))
                gh, gw, _ = native.shape
                fg_ys = np.where(out16[..., 3] > 0)[0]
                fg_xs = np.where(out16[..., 3] > 0)[1]
                out_w = int(fg_xs.max() - fg_xs.min() + 1)
                out_h = int(fg_ys.max() - fg_ys.min() + 1)
                print(
                    f"{filename} [{r},{c}] -> {name:24s} "
                    f"bbox={bw}x{bh} pitch={pitch:.2f} native={gw}x{gh} -> {out_w}x{out_h} on 16x16"
                )

    build_contact_sheet(preview_entries)
    print(f"\nSaved {len(preview_entries)} 16x16 PNGs and contact sheet: {PREVIEW_PATH}")


if __name__ == "__main__":
    main()
