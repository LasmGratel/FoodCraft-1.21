from __future__ import annotations

import shutil
import numpy as np
from PIL import Image

from scripts.slice_v3_8x8_atlases import (
    FLOW_DIR,
    ITEM_DIR,
    SCRATCH_DIR,
    build_contact_sheet,
    clean_small_specks,
    compute_bg_mask,
    detect_texel_grid,
    fit_to_target,
    sample_native_grid,
)

V3_ATLAS_3_MAP: list[list[str | None]] = [
    [
        "iron_knife",
        "gold_knife",
        "diamond_knife",
        "emerald_knife",
        "chocolate_dust",
        "salt",
        "starches",
        "flour",
    ],
    [
        "sticky_rice_flour",
        "lawei_flavor",
        "sticky_rice_dough",
        "peanut_tangyuan_stuffing",
        "red_bean_paste",
        "dumpling_meat",
        "milled_rice",
        "jinkela",
    ],
    [
        "potato_shredded",
        "tofu_shredded",
        "carrot_shredded",
        "white_radish_shredded",
        "dough_shredded",
        "squid_slice",
        "potato_sliced",
        "fried_potato_chips",
    ],
    ["chili_tofu_strip", "sweet_potato", "cooked_sweet_potato", None, None, None, None, None],
    [None] * 8,
    [None] * 8,
    [None] * 8,
    [None] * 8,
]


def clean_sweet_potato_steam(native: np.ndarray) -> np.ndarray:
    """Remove #FF00FF bleed from the 3 steam wisps above cooked_sweet_potato."""
    out = native.copy()
    h, w, _ = out.shape
    body_top = h
    for y in range(h):
        if (out[y, :, 3] > 0).sum() >= 10:
            body_top = y
            break
    for y in range(body_top):
        for x in range(w):
            r, g, b, a = [int(v) for v in out[y, x]]
            if a > 0 and r > 150 and b > 150 and ((r - g) > 12 or (b - g) > 12):
                out[y, x, :3] = np.array([245, 242, 238], dtype=np.uint8)
    return out


def strip_exterior_magenta_fringe(native: np.ndarray, protect_magenta_skin: bool) -> np.ndarray:
    """Clean 1-texel #FF00FF JPEG fringe specks adjacent to transparency on non-purple items."""
    out = native.copy()
    if protect_magenta_skin:
        return out
    alpha = out[..., 3] > 0
    pad = np.pad(alpha, 1, mode="constant", constant_values=False)
    adj_trans = (~pad[:-2, 1:-1]) | (~pad[2:, 1:-1]) | (~pad[1:-1, :-2]) | (~pad[1:-1, 2:])
    r = out[..., 0].astype(np.int16)
    g = out[..., 1].astype(np.int16)
    b = out[..., 2].astype(np.int16)
    fringe = alpha & adj_trans & (b > 90) & ((b - g) > 35) & ((r - g) > 40)
    out[fringe] = 0
    return out


def main() -> None:
    ITEM_DIR.mkdir(parents=True, exist_ok=True)
    atlas = np.array(Image.open(FLOW_DIR / "v3_atlas_3_ingredients_tools.jpg").convert("RGB"))
    assert atlas.shape[:2] == (2048, 2048), f"Unexpected atlas shape {atlas.shape}"

    entries: list[tuple[str, np.ndarray]] = []
    for r in range(8):
        for c in range(8):
            name = V3_ATLAS_3_MAP[r][c]
            if name is None:
                continue
            cell = atlas[r * 256 : (r + 1) * 256, c * 256 : (c + 1) * 256]
            bg = compute_bg_mask(cell)
            fg = clean_small_specks(~bg, min_area=8)
            ys, xs = np.where(fg)
            if len(xs) == 0:
                raise RuntimeError(f"Empty foreground for {name} in [{r},{c}]")
            bbox = (int(xs.min()), int(ys.min()), int(xs.max()), int(ys.max()))
            bw = bbox[2] - bbox[0] + 1
            bh = bbox[3] - bbox[1] + 1

            pitch, ox, oy = detect_texel_grid(cell, bbox, (7.75, 9.25))
            native = sample_native_grid(cell, fg, bbox, pitch, ox, oy)
            if name == "cooked_sweet_potato":
                native = clean_sweet_potato_steam(native)
            native = strip_exterior_magenta_fringe(
                native,
                protect_magenta_skin=(name in {"sweet_potato", "cooked_sweet_potato", "red_bean_paste", "dumpling_meat", "diamond_knife"}),
            )
            out = fit_to_target(native, 32)

            Image.fromarray(out, mode="RGBA").save(ITEM_DIR / f"{name}.png", format="PNG")
            entries.append((name, out))
            gh, gw, _ = native.shape
            print(f"[{r},{c}] -> {name:26s} bbox={bw}x{bh} pitch={pitch:.2f} native={gw}x{gh} -> 32x32")

    shutil.copyfile(ITEM_DIR / "iron_knife.png", ITEM_DIR / "kitchen_knife.png")
    print("Copied iron_knife.png -> kitchen_knife.png")

    preview_path = SCRATCH_DIR / "preview_v3_atlas_3_ingredients_tools.png"
    build_contact_sheet(entries, 32, preview_path, zoom=5)
    print(f"\nDone! Sliced {len(entries)} 32x32 textures and contact sheet: {preview_path}")


if __name__ == "__main__":
    main()
