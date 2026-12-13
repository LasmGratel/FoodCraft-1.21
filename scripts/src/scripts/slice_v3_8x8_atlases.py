from __future__ import annotations

from collections import deque
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

FLOW_DIR = Path(r"e:\FoodCraft-1.20\flow_atlases")
ITEM_DIR = Path(r"e:\FoodCraft-1.20\src\main\resources\assets\foodcraft\textures\item")
BLOCK_DIR = Path(r"e:\FoodCraft-1.20\src\main\resources\assets\foodcraft\textures\block")
SCRATCH_DIR = Path(
    r"C:\Users\lasm_\.gemini\antigravity\brain\27144095-98e8-4834-bdb6-4dedfaf85561\scratch"
)

V3_ATLAS_1_MAP: list[list[str | None]] = [
    [
        "carrot_juice",
        "apple_juice",
        "melon_juice",
        "strawberry_juice",
        "grape_juice",
        "grapefruit_juice",
        "cherry_juice",
        "coconut_juice",
    ],
    [
        "banana_juice",
        "peach_juice",
        "persimmon_juice",
        "pomegranate_juice",
        "hawthorn_juice",
        "loquat_juice",
        "lemon_juice",
        "papaya_juice",
    ],
    [
        "longan_juice",
        "mango_juice",
        "litchi_juice",
        "pear_juice",
        "orange_juice",
        "date_juice",
        "golden_apple_juice",
        "golden_grape_juice",
    ],
    [
        "soymilk",
        "tea",
        "milk_tea",
        "coffee",
        "hot_chocolate",
        "chocolate_milk",
        "coconut_juice_milk",
        "soybean_milk",
    ],
    [
        "cola",
        "fanta",
        "sprite",
        "purified_water",
        "sugar_with_water",
        "soy_sauce",
        "peanut_oil",
        "vinegar",
    ],
    [
        "wine",
        "spirit",
        "grape_liqueur",
        "apple_liqueur",
        "litchi_liqueur",
        "peach_liqueur",
        "mango_liqueur",
        "lemon_liqueur",
    ],
    [
        "pomegranate_liqueur",
        "golden_grape_liqueur",
        "golden_apple_liqueur",
        None,
        None,
        None,
        None,
        None,
    ],
    [None] * 8,
]

V3_ATLAS_2_MAP: list[list[str | None]] = [
    [
        "original_ice_cream",
        "strawberry_ice_cream",
        "grape_ice_cream",
        "mango_ice_cream",
        "peach_ice_cream",
        "cherry_ice_cream",
        "banana_ice_cream",
        "coconut_ice_cream",
    ],
    [
        "lemon_ice_cream",
        "orange_ice_cream",
        "pear_ice_cream",
        "litchi_ice_cream",
        "grapefruit_ice_cream",
        "persimmon_ice_cream",
        "pomegranate_ice_cream",
        "hawthorn_ice_cream",
    ],
    [
        "date_ice_cream",
        "loquat_ice_cream",
        "papaya_ice_cream",
        "longan_ice_cream",
        None,
        None,
        None,
        None,
    ],
    [
        "grapefruit_jam",
        "cherry_jam",
        "coconut_jam",
        "banana_jam",
        "peach_jam",
        "persimmon_jam",
        "pomegranate_jam",
        "hawthorn_jam",
    ],
    [
        "loquat_jam",
        "lemon_jam",
        "papaya_jam",
        "longan_jam",
        "mango_jam",
        "litchi_jam",
        "pear_jam",
        "orange_jam",
    ],
    [
        "date_jam",
        None,
        None,
        None,
        None,
        None,
        None,
        None,
    ],
    [
        "__COOKING_OIL__",
        None,
        None,
        None,
        None,
        None,
        None,
        None,
    ],
    [None] * 8,
]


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


def clean_small_specks(fg: np.ndarray, min_area: int = 8) -> np.ndarray:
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
    cell: np.ndarray, bbox: tuple[int, int, int, int], pitch_range: tuple[float, float]
) -> tuple[float, float, float]:
    min_x, min_y, max_x, max_y = bbox
    pad = 8
    x0 = max(0, min_x - pad)
    x1 = min(cell.shape[1], max_x + 1 + pad)
    y0 = max(0, min_y - pad)
    y1 = min(cell.shape[0], max_y + 1 + pad)

    sub = cell[y0:y1, x0:x1].astype(np.float32)
    dx = np.abs(np.diff(sub, axis=1)).sum(axis=(0, 2))
    dy = np.abs(np.diff(sub, axis=0)).sum(axis=(1, 2))

    kernel = np.array([0.5, 1.0, 0.5], dtype=np.float32)
    gx = np.convolve(dx, kernel, mode="same")
    gy = np.convolve(dy, kernel, mode="same")
    gx /= max(float(gx.mean()), 1e-6)
    gy /= max(float(gy.mean()), 1e-6)

    def best_phase(profile: np.ndarray, p: float, offset_base: int) -> tuple[float, float]:
        n = len(profile)
        best_score = -1.0
        best_o = 0.0
        steps = max(24, int(round(p * 3)))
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
    min_x, min_y, max_x, max_y = bbox
    h, w = fg.shape

    kx0 = int(np.floor((min_x - ox) / pitch + 0.15))
    kx1 = int(np.ceil((max_x + 1 - ox) / pitch - 0.15)) - 1
    ky0 = int(np.floor((min_y - oy) / pitch + 0.15))
    ky1 = int(np.ceil((max_y + 1 - oy) / pitch - 0.15)) - 1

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

    alpha = out[..., 3] > 0
    if alpha.any():
        ys, xs = np.where(alpha)
        out = out[ys.min() : ys.max() + 1, xs.min() : xs.max() + 1]
    return out


def _drop_least_important_slices(arr: np.ndarray, target_len: int, axis: int) -> np.ndarray:
    cur = arr
    balance = 0
    while cur.shape[axis] > target_len:
        length = cur.shape[axis]
        mid = (length - 1) / 2.0
        best_idx = 1
        best_cost = float("inf")
        for i in range(1, length - 1):
            s_prev = np.take(cur, i - 1, axis=axis).astype(np.int32)
            s_curr = np.take(cur, i, axis=axis).astype(np.int32)
            s_next = np.take(cur, i + 1, axis=axis).astype(np.int32)
            diff_prev = float(np.abs(s_curr - s_prev).sum())
            diff_next = float(np.abs(s_curr - s_next).sum())
            fg_curr = s_curr[..., 3] > 0
            fg_prev = s_prev[..., 3] > 0
            fg_next = s_next[..., 3] > 0
            isolated = int((fg_curr & (~fg_prev) & (~fg_next)).sum())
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


def clean_mug_steam_magenta(sprite: np.ndarray, name: str) -> np.ndarray:
    """Remove #FF00FF JPEG bleed from detached steam wisps above mug rims."""
    out = sprite.copy()
    h, w, _ = out.shape
    rim_y = h
    for y in range(h):
        if (out[y, :, 3] > 0).sum() >= 12:
            rim_y = y
            break
    target_rgb = np.array([225, 245, 218], dtype=np.uint8) if name == "tea" else np.array([245, 242, 238], dtype=np.uint8)
    for y in range(rim_y):
        for x in range(w):
            r, g, b, a = [int(v) for v in out[y, x]]
            if a > 0 and r > 150 and b > 150 and ((r - g) > 12 or (b - g) > 12):
                out[y, x, :3] = target_rgb
    return out


def fit_to_target(native: np.ndarray, target: int, offset_x: int = 0) -> np.ndarray:
    """Fit denoised native texel grid onto target x target RGBA canvas with optional X offset."""
    gh, gw, _ = native.shape
    canvas = np.zeros((target, target, 4), dtype=np.uint8)

    if gw <= target and gh <= target:
        dx = max(0, min(target - gw, (target - gw) // 2 + offset_x))
        dy = (target - gh) // 2
        canvas[dy : dy + gh, dx : dx + gw] = native
        return canvas

    scale = min(target / gw, target / gh)
    raw_w = gw * scale
    tw = max(1, min(target, int(round(raw_w))))
    if gw % 2 == 0 and gw <= target:
        even_cand = int(round(raw_w / 2.0)) * 2
        even_cand = max(2, min(target - (target % 2), even_cand))
        if abs(even_cand - raw_w) <= 0.55:
            tw = even_cand
    th = max(1, min(target, int(round(gh * scale))))

    resized = _drop_least_important_slices(native, tw, axis=1)
    resized = _drop_least_important_slices(resized, th, axis=0)
    dx = max(0, min(target - tw, (target - tw) // 2 + offset_x))
    dy = (target - th) // 2
    canvas[dy : dy + th, dx : dx + tw] = resized
    return canvas


def extract_cooking_oil_strips(cell: np.ndarray) -> np.ndarray:
    """Sample 256x256 oil fluid tile to crisp 16x16 base and write 16x256 still & flow PNGs."""
    base = np.zeros((16, 16, 4), dtype=np.uint8)
    for ty in range(16):
        y0 = ty * 16 + 4
        y1 = ty * 16 + 12
        for tx in range(16):
            x0 = tx * 16 + 4
            x1 = tx * 16 + 12
            patch = cell[y0:y1, x0:x1].reshape(-1, 3)
            med = np.median(patch, axis=0).round().astype(np.uint8)
            base[ty, tx, :3] = med
            base[ty, tx, 3] = 255

    frames = 16
    still = np.zeros((16 * frames, 16, 4), dtype=np.uint8)
    flow = np.zeros((16 * frames, 16, 4), dtype=np.uint8)
    ys, xs = np.meshgrid(np.arange(16), np.arange(16), indexing="ij")

    for fr in range(frames):
        phase = (fr / frames) * np.pi * 2.0
        still_factor = 1.0 + 0.045 * np.sin(phase + xs * 0.45 + ys * 0.35)
        still_rgb = np.clip(np.round(base[..., :3] * still_factor[..., None]), 0, 255).astype(np.uint8)
        still[fr * 16 : (fr + 1) * 16, :, :3] = still_rgb
        still[fr * 16 : (fr + 1) * 16, :, 3] = 255

        src_y = (ys - fr) % 16
        scrolled = base[src_y, xs]
        flow_factor = 1.0 + 0.03 * np.sin(phase + ys * 0.45)
        flow_rgb = np.clip(np.round(scrolled[..., :3] * flow_factor[..., None]), 0, 255).astype(np.uint8)
        flow[fr * 16 : (fr + 1) * 16, :, :3] = flow_rgb
        flow[fr * 16 : (fr + 1) * 16, :, 3] = 255

    BLOCK_DIR.mkdir(parents=True, exist_ok=True)
    Image.fromarray(still, mode="RGBA").save(BLOCK_DIR / "cooking_oil_still.png", format="PNG")
    Image.fromarray(flow, mode="RGBA").save(BLOCK_DIR / "cooking_oil_flow.png", format="PNG")
    return base


def build_contact_sheet(
    entries: list[tuple[str, np.ndarray]], sprite_size: int, out_path: Path, zoom: int
) -> None:
    cols = 8
    rows = (len(entries) + cols - 1) // cols
    cell_px = sprite_size * zoom
    tile_w = cell_px + 18
    tile_h = cell_px + 28
    sheet = Image.new("RGBA", (cols * tile_w, rows * tile_h), (26, 26, 30, 255))
    draw = ImageDraw.Draw(sheet)

    chk_px = np.zeros((cell_px, cell_px, 4), dtype=np.uint8)
    for ty in range(sprite_size):
        for tx in range(sprite_size):
            c = 50 if (tx + ty) % 2 == 0 else 70
            chk_px[ty * zoom : (ty + 1) * zoom, tx * zoom : (tx + 1) * zoom] = [c, c, c, 255]
    chk = Image.fromarray(chk_px, mode="RGBA")

    for idx, (name, arr) in enumerate(entries):
        r = idx // cols
        c = idx % cols
        x0 = c * tile_w + 9
        y0 = r * tile_h + 6
        sheet.paste(chk, (x0, y0))
        zoomed = Image.fromarray(arr, mode="RGBA").resize((cell_px, cell_px), Image.Resampling.NEAREST)
        sheet.alpha_composite(zoomed, (x0, y0))
        label = name[:22]
        draw.text((x0, y0 + cell_px + 4), label, fill=(235, 235, 240, 255))

    out_path.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out_path, format="PNG")


def process_atlas(
    filename: str,
    cell_map: list[list[str | None]],
    target_size: int,
    pitch_range: tuple[float, float],
    preview_name: str,
    zoom: int,
) -> int:
    atlas = np.array(Image.open(FLOW_DIR / filename).convert("RGB"))
    h, w, _ = atlas.shape
    assert h == 2048 and w == 2048, f"Expected 2048x2048 for {filename}, got {w}x{h}"

    entries: list[tuple[str, np.ndarray]] = []
    for r in range(8):
        for c in range(8):
            name = cell_map[r][c]
            if name is None:
                continue
            cell = atlas[r * 256 : (r + 1) * 256, c * 256 : (c + 1) * 256]

            if name == "__COOKING_OIL__":
                oil_base = extract_cooking_oil_strips(cell)
                entries.append(("cooking_oil_16", oil_base))
                print(f"{filename} [{r},{c}] -> cooking_oil_still/flow (16x16 base -> 16x256)")
                continue

            bg = compute_bg_mask(cell)
            fg = clean_small_specks(~bg, min_area=8)
            ys, xs = np.where(fg)
            if len(xs) == 0:
                raise RuntimeError(f"Empty foreground for {name} in {filename} [{r},{c}]")
            bbox = (int(xs.min()), int(ys.min()), int(xs.max()), int(ys.max()))
            bw = bbox[2] - bbox[0] + 1
            bh = bbox[3] - bbox[1] + 1

            pitch, ox, oy = detect_texel_grid(cell, bbox, pitch_range)
            native = sample_native_grid(cell, fg, bbox, pitch, ox, oy)
            if name in {"soymilk", "tea", "coffee", "hot_chocolate"}:
                native = clean_mug_steam_magenta(native, name)
            offset_x = 2 if name.endswith("_juice") else 0
            out = fit_to_target(native, target_size, offset_x=offset_x)

            Image.fromarray(out, mode="RGBA").save(ITEM_DIR / f"{name}.png", format="PNG")
            entries.append((name, out))
            gh, gw, _ = native.shape
            print(
                f"{filename} [{r},{c}] -> {name:24s} "
                f"bbox={bw}x{bh} pitch={pitch:.2f} native={gw}x{gh} -> {target_size}x{target_size}"
            )

    build_contact_sheet(entries, target_size, SCRATCH_DIR / preview_name, zoom)
    return len(entries)


def main() -> None:
    ITEM_DIR.mkdir(parents=True, exist_ok=True)
    n1 = process_atlas(
        "v3_atlas_1_drinks_liqueurs.jpg",
        V3_ATLAS_1_MAP,
        target_size=32,
        pitch_range=(7.25, 9.25),
        preview_name="preview_v3_atlas_1_drinks_liqueurs.png",
        zoom=5,
    )
    n2 = process_atlas(
        "v3_atlas_2_icecreams_jams.jpg",
        V3_ATLAS_2_MAP,
        target_size=16,
        pitch_range=(11.5, 15.0),
        preview_name="preview_v3_atlas_2_icecreams_jams.png",
        zoom=9,
    )
    print(f"\nDone! Processed {n1} entries from atlas 1 and {n2} entries from atlas 2.")


if __name__ == "__main__":
    main()
