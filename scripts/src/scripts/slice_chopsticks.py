from __future__ import annotations

from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

ATLAS_PATH = Path(r"e:\FoodCraft-1.20\flow_atlases\Minecraft_chopstick_sprite_sheet_7da4ad69.jpg")
ITEM_DIR = Path(r"e:\FoodCraft-1.20\src\main\resources\assets\foodcraft\textures\item")
SCRATCH_DIR = Path(
    r"C:\Users\lasm_\.gemini\antigravity\brain\3296d27f-a449-48a6-9c0d-9aa3d7b98aa1\scratch"
)

V_MAP: dict[int, int] = {
    12: 19,  # Stick 1 top-left outline
    13: 20,  # Stick 1 bright core / nodes / gold cap
    14: 22,  # Stick 1 lower-right outline
    16: 24,  # Stick 2 top-left outline
    17: 25,  # Stick 2 bright core / nodes / gold cap
    18: 27,  # Stick 2 lower-right outline
}


def sample_cell_24x24(atlas: np.ndarray, row: int, col: int) -> np.ndarray:
    """Sample a 4x4 atlas cell (512x512) onto its exact native 24x24 grid using core pixel medians."""
    cell = atlas[row * 512 : (row + 1) * 512, col * 512 : (col + 1) * 512]
    step = 512.0 / 24.0
    out = np.zeros((24, 24, 4), dtype=np.uint8)
    for gy in range(24):
        iy0 = int(round((gy + 0.25) * step))
        iy1 = max(iy0 + 1, int(round((gy + 0.75) * step)))
        for gx in range(24):
            ix0 = int(round((gx + 0.25) * step))
            ix1 = max(ix0 + 1, int(round((gx + 0.75) * step)))
            patch = cell[iy0:iy1, ix0:ix1].reshape(-1, 3)
            out[gy, gx, :3] = np.median(patch, axis=0).round().astype(np.uint8)
            out[gy, gx, 3] = 255
    return out


def strip_magenta(rgba: np.ndarray) -> np.ndarray:
    """Strip #FF00FF magenta background and adjacent magenta fringe pixels cleanly."""
    rgb = rgba[..., :3].astype(np.int16)
    r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]
    primary = (r > 180) & (b > 180) & (g < 95) & ((r - g) > 85) & ((b - g) > 85)
    fringe = (r > 145) & (b > 140) & (g < 95) & ((r - g) > 55) & ((b - g) > 50)

    adj = np.zeros_like(primary)
    adj[1:, :] |= primary[:-1, :]
    adj[:-1, :] |= primary[1:, :]
    adj[:, 1:] |= primary[:, :-1]
    adj[:, :-1] |= primary[:, 1:]

    bg = primary | (fringe & adj)
    out = rgba.copy()
    out[bg, 3] = 0
    return out


def resample_diagonal_24_to_16(clean24: np.ndarray) -> np.ndarray:
    """Resample 24x24 45-degree diagonal chopsticks cleanly onto a razor-straight 16x16 grid."""
    assert clean24.shape == (24, 24, 4), f"Expected 24x24x4, got {clean24.shape}"
    out16 = np.zeros((16, 16, 4), dtype=np.uint8)
    for y in range(16):
        for x in range(16):
            v_dst = x + y
            if v_dst not in V_MAP:
                continue
            v_src = V_MAP[v_dst]
            u_dst = x - y
            if abs(u_dst) > 12 and v_dst in (13, 17):
                continue
            u_f = u_dst * (17.0 / 13.0)
            # Round to nearest integer u_src sharing parity with v_src so (x_src, y_src) are exact integers
            k = round((u_f - v_src) / 2.0)
            u_src = v_src + 2 * k
            x_src = (v_src + u_src) // 2
            y_src = (v_src - u_src) // 2
            if 0 <= x_src < 24 and 0 <= y_src < 24 and clean24[y_src, x_src, 3] > 0:
                out16[y, x] = clean24[y_src, x_src]
    return out16


def build_preview(entries: list[tuple[str, np.ndarray]]) -> Path:
    cell_px = 256
    tile_w, tile_h = 280, 300
    sheet = Image.new("RGBA", (len(entries) * tile_w, tile_h), (24, 24, 28, 255))
    draw = ImageDraw.Draw(sheet)

    chk_px = np.zeros((cell_px, cell_px, 4), dtype=np.uint8)
    sq = 16
    for ty in range(16):
        for tx in range(16):
            c = 46 if (tx + ty) % 2 == 0 else 66
            chk_px[ty * sq : (ty + 1) * sq, tx * sq : (tx + 1) * sq] = [c, c, c, 255]
    chk = Image.fromarray(chk_px, mode="RGBA")

    for idx, (name, arr) in enumerate(entries):
        x0 = idx * tile_w + 12
        y0 = 10
        sheet.paste(chk, (x0, y0))
        zoomed = Image.fromarray(arr, mode="RGBA").resize(
            (cell_px, cell_px), Image.Resampling.NEAREST
        )
        sheet.alpha_composite(zoomed, (x0, y0))
        draw.text((x0, y0 + cell_px + 8), name, fill=(235, 235, 240, 255))

    out_path = SCRATCH_DIR / "preview_chopsticks_16x16.png"
    out_path.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out_path, format="PNG")
    return out_path


def main() -> None:
    ITEM_DIR.mkdir(parents=True, exist_ok=True)
    atlas = np.array(Image.open(ATLAS_PATH).convert("RGB"))
    assert atlas.shape[:2] == (2048, 2048), f"Unexpected atlas shape {atlas.shape}"

    targets = [
        ("bamboo_chopsticks", 1, 1),  # 1-based (2,2)
        ("wooden_chopsticks", 2, 3),  # 1-based (3,4)
    ]

    entries: list[tuple[str, np.ndarray]] = []
    for name, r, c in targets:
        native24 = sample_cell_24x24(atlas, r, c)
        clean24 = strip_magenta(native24)
        out16 = resample_diagonal_24_to_16(clean24)
        Image.fromarray(out16, mode="RGBA").save(ITEM_DIR / f"{name}.png", format="PNG")
        entries.append((name, out16))
        print(f"Saved {ITEM_DIR / (name + '.png')} (16x16)")

    preview = build_preview(entries)
    print(f"Preview saved to {preview}")


if __name__ == "__main__":
    main()
