#!/usr/bin/env python3
"""Extract exact Minecraft default font glyph advance widths into VFM1 paged binary format."""

from __future__ import annotations

import argparse
import json
import struct
import zipfile
import zlib
from pathlib import Path

MISSING_ENTRY = 0xFF
TOTAL_CODEPOINTS = 0x110000
PAGE_SIZE = 256
PAGE_COUNT = TOTAL_CODEPOINTS // PAGE_SIZE


def read_png_alpha(data: bytes) -> tuple[int, int, bytearray]:
    """Decode a PNG image and return (width, height, alpha_or_luminance_bytes)."""
    if data[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError("Invalid PNG signature")

    pos = 8
    idat = bytearray()
    width = height = bit_depth = color_type = 0
    plte_trns: bytes | None = None

    while pos < len(data):
        length = struct.unpack(">I", data[pos : pos + 4])[0]
        ctype = data[pos + 4 : pos + 8]
        chunk = data[pos + 8 : pos + 8 + length]
        pos += 12 + length
        if ctype == b"IHDR":
            width, height, bit_depth, color_type, comp, filt, interlace = struct.unpack(">IIBBBBB", chunk)
            if interlace != 0:
                raise ValueError(f"Interlaced PNGs are not supported (interlace={interlace})")
        elif ctype == b"tRNS":
            plte_trns = chunk
        elif ctype == b"IDAT":
            idat.extend(chunk)
        elif ctype == b"IEND":
            break

    raw = zlib.decompress(bytes(idat))
    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[color_type]
    bits_per_pixel = channels * bit_depth
    bpp = max(1, (bits_per_pixel + 7) // 8)
    stride = (width * bits_per_pixel + 7) // 8
    recon = bytearray(height * stride)

    def paeth(a: int, b: int, c: int) -> int:
        p = a + b - c
        pa = abs(p - a)
        pb = abs(p - b)
        pc = abs(p - c)
        if pa <= pb and pa <= pc:
            return a
        if pb <= pc:
            return b
        return c

    src = 0
    for y in range(height):
        ft = raw[src]
        src += 1
        row_start = y * stride
        for x in range(stride):
            v = raw[src]
            src += 1
            a = recon[row_start + x - bpp] if x >= bpp else 0
            b = recon[row_start - stride + x] if y > 0 else 0
            c = recon[row_start - stride + x - bpp] if (y > 0 and x >= bpp) else 0
            if ft == 0:
                r = v
            elif ft == 1:
                r = (v + a) & 0xFF
            elif ft == 2:
                r = (v + b) & 0xFF
            elif ft == 3:
                r = (v + ((a + b) >> 1)) & 0xFF
            elif ft == 4:
                r = (v + paeth(a, b, c)) & 0xFF
            else:
                raise ValueError(f"Unknown PNG filter type: {ft}")
            recon[row_start + x] = r

    out = bytearray(width * height)
    if color_type == 6 and bit_depth == 8:
        for i in range(width * height):
            out[i] = recon[i * 4 + 3]
    elif color_type == 4 and bit_depth == 8:
        for i in range(width * height):
            out[i] = recon[i * 2 + 1]
    elif color_type == 0 and bit_depth == 8:
        out[:] = recon
    elif color_type == 3:
        mask = (1 << bit_depth) - 1
        ppb = 8 // bit_depth
        for y in range(height):
            row_start = y * stride
            for x in range(width):
                byte = recon[row_start + (x // ppb)]
                shift = 8 - bit_depth * ((x % ppb) + 1)
                idx = (byte >> shift) & mask
                out[y * width + x] = plte_trns[idx] if (plte_trns is not None and idx < len(plte_trns)) else 255
    else:
        raise ValueError(f"Unsupported PNG format (color_type={color_type}, bit_depth={bit_depth})")

    return width, height, out


def extract_metrics(client_jar: Path, unifont_json: Path, unifont_zip: Path) -> tuple[bytearray, int]:
    """Build the 0x110000-entry font metric byte table from MC 26.4 font providers."""
    table = bytearray([MISSING_ENTRY] * TOTAL_CODEPOINTS)
    glyph_count = 0

    def put_if_absent(cp: int, advance: int, is_unihex: bool) -> None:
        nonlocal glyph_count
        if 0 <= cp < TOTAL_CODEPOINTS and table[cp] == MISSING_ENTRY:
            table[cp] = (advance & 0x3F) | (0x40 if is_unihex else 0)
            glyph_count += 1

    with zipfile.ZipFile(client_jar) as zf:
        # 1. SpaceProvider (assets/minecraft/font/include/space.json)
        space_def = json.loads(zf.read("assets/minecraft/font/include/space.json"))
        for provider in space_def.get("providers", []):
            if provider.get("type") != "space":
                continue
            for ch, adv in provider.get("advances", {}).items():
                if len(ch) != 1:
                    raise ValueError(f"Expected single character in space advances, got {ch!r}")
                put_if_absent(ord(ch), int(adv), False)

        # 2. BitmapProviders (assets/minecraft/font/include/default.json)
        default_def = json.loads(zf.read("assets/minecraft/font/include/default.json"))
        for provider in default_def.get("providers", []):
            if provider.get("type") != "bitmap":
                continue
            rel = provider["file"].removeprefix("minecraft:")
            w, h, alpha = read_png_alpha(zf.read(f"assets/minecraft/textures/{rel}"))
            grid = [[ord(c) for c in row] for row in provider["chars"]]
            cell_w = w // len(grid[0])
            cell_h = h // len(grid)
            target_h = int(provider.get("height", 8))
            scale = float(target_h) / float(cell_h)

            # Match CodepointMap.put behavior within a single bitmap provider (last entry wins)
            provider_entries: dict[int, int] = {}
            for r_idx, row in enumerate(grid):
                for c_idx, cp in enumerate(row):
                    if cp == 0:
                        continue
                    actual = 0
                    for gx in range(cell_w - 1, -1, -1):
                        px = c_idx * cell_w + gx
                        if any(alpha[(r_idx * cell_h + gy) * w + px] != 0 for gy in range(cell_h)):
                            actual = gx + 1
                            break
                    adv = int(0.5 + float(actual) * scale) + 1
                    provider_entries[cp] = adv

            for cp, adv in provider_entries.items():
                put_if_absent(cp, adv, False)

    # 3. UnihexProvider (unifont.json + unifont.zip)
    uni_def = json.loads(unifont_json.read_text(encoding="utf-8"))
    for provider in uni_def.get("providers", []):
        if provider.get("filter"):
            continue
        if provider.get("type") != "unihex":
            continue

        hex_map: dict[int, str] = {}
        with zipfile.ZipFile(unifont_zip) as uzf:
            for name in uzf.namelist():
                if not name.endswith(".hex"):
                    continue
                for raw_line in uzf.read(name).decode("ascii").splitlines():
                    if not raw_line:
                        continue
                    cp_hex, bits_hex = raw_line.split(":")
                    hex_map[int(cp_hex, 16)] = bits_hex

        for ov in provider.get("size_overrides", []):
            left = int(ov["left"])
            right = int(ov["right"])
            adv = ((right - left + 1) // 2) + 1
            for cp in range(ord(ov["from"]), ord(ov["to"]) + 1):
                if hex_map.pop(cp, None) is not None:
                    put_if_absent(cp, adv, True)

        for cp, bits_hex in hex_map.items():
            n = len(bits_hex)
            if n == 32:
                bit_width, shift, step = 8, 24, 2
            elif n == 64:
                bit_width, shift, step = 16, 16, 4
            elif n == 96:
                bit_width, shift, step = 24, 8, 6
            elif n == 128:
                bit_width, shift, step = 32, 0, 8
            else:
                raise ValueError(f"Unsupported unihex row length {n} for U+{cp:04X}")

            mask = 0
            for row_i in range(16):
                row_val = int(bits_hex[row_i * step : (row_i + 1) * step], 16)
                mask |= (row_val << shift) & 0xFFFFFFFF

            if mask == 0:
                left, right = 0, bit_width
            else:
                left = 32 - mask.bit_length()
                tz = (mask & -mask).bit_length() - 1
                right = 32 - tz - 1

            adv = ((right - left + 1) // 2) + 1
            put_if_absent(cp, adv, True)

    return table, glyph_count


def encode_vfm1(table: bytearray) -> tuple[bytes, int]:
    """Encode a 0x110000 byte table into deduplicated 256-entry VFM1 paged binary format."""
    if len(table) != TOTAL_CODEPOINTS:
        raise ValueError(f"Expected {TOTAL_CODEPOINTS} bytes, got {len(table)}")

    pages: list[bytes] = []
    page_map: dict[bytes, int] = {}
    index: list[int] = []

    for page_idx in range(PAGE_COUNT):
        page = bytes(table[page_idx * PAGE_SIZE : (page_idx + 1) * PAGE_SIZE])
        pid = page_map.get(page)
        if pid is None:
            pid = len(pages)
            page_map[page] = pid
            pages.append(page)
        index.append(pid)

    header = struct.pack(">4sHH", b"VFM1", PAGE_COUNT, len(pages))
    index_bytes = struct.pack(f">{len(index)}H", *index)
    payload = header + index_bytes + b"".join(pages)
    return payload, len(pages)


def main() -> None:
    parser = argparse.ArgumentParser(description="Generate VFM1 font width table from MC 26.4 assets.")
    parser.add_argument("--client-jar", type=Path, required=True)
    parser.add_argument("--unifont-json", type=Path, required=True)
    parser.add_argument("--unifont-zip", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()

    table, glyph_count = extract_metrics(args.client_jar, args.unifont_json, args.unifont_zip)
    payload, unique_pages = encode_vfm1(table)

    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_bytes(payload)
    print(
        f"Generated {args.output}: glyphs={glyph_count}, "
        f"unique_pages={unique_pages}/{PAGE_COUNT}, bytes={len(payload)}"
    )


if __name__ == "__main__":
    main()
