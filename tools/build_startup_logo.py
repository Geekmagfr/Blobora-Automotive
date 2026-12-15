#!/usr/bin/env python3
"""Build the lossless WebP logos of the Launcher startup screen (LCH-19).

Needs `cwebp` and `dwebp` (libwebp). The source keeps its drawing and transparency:
margins are trimmed and, for the dark theme only, the dark blue name becomes light.
The source is never enlarged.
"""
import pathlib
import subprocess
import tempfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
SOURCE = ROOT / "img/logo/Logo_BLOBORA.png"
TARGET = ROOT / "apps/launcher/startup"
NAME_TOP = 665  # first row of the "BLOBORA" name in the 1536 x 1024 source
NAME_LIGHT = bytes((232, 241, 248))
VISIBLE_ALPHA = 48


def read_pam(path):
    data = path.read_bytes()
    head, pixels = data.split(b"ENDHDR\n", 1)
    fields = dict(line.split(b" ", 1) for line in head.splitlines()[1:] if b" " in line)
    width, height = int(fields[b"WIDTH"]), int(fields[b"HEIGHT"])
    if int(fields[b"DEPTH"]) != 4 or len(pixels) != width * height * 4:
        raise SystemExit("RGBA source expected")
    return width, height, pixels


def main():
    TARGET.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as folder:
        work = pathlib.Path(folder)
        subprocess.run(["cwebp", "-quiet", "-lossless", str(SOURCE), "-o", str(work / "source.webp")], check=True)
        subprocess.run(["dwebp", "-quiet", str(work / "source.webp"), "-pam", "-o", str(work / "source.pam")], check=True)
        width, height, pixels = read_pam(work / "source.pam")
        alpha = pixels[3::4]
        rows = [y for y in range(height) if max(alpha[y * width:(y + 1) * width]) >= VISIBLE_ALPHA]
        columns = [x for x in range(width) if max(alpha[x::width]) >= VISIBLE_ALPHA]
        top, bottom, left, right = rows[0], rows[-1] + 1, columns[0], columns[-1] + 1
        for theme in ("light", "dark"):
            out = bytearray()
            for y in range(top, bottom):
                row = bytearray(pixels[(y * width + left) * 4:(y * width + right) * 4])
                if theme == "dark" and y >= NAME_TOP:
                    for x in range(0, len(row), 4):
                        row[x:x + 3] = NAME_LIGHT
                out += row
            header = f"P7\nWIDTH {right - left}\nHEIGHT {bottom - top}\nDEPTH 4\nMAXVAL 255\nTUPLTYPE RGB_ALPHA\nENDHDR\n"
            (work / f"{theme}.pam").write_bytes(header.encode() + bytes(out))
            target = TARGET / f"blobora-logo-{theme}.webp"
            subprocess.run(["cwebp", "-quiet", "-lossless", "-z", "9", str(work / f"{theme}.pam"), "-o", str(target)], check=True)
            print(target.relative_to(ROOT), f"{right - left}x{bottom - top}", target.stat().st_size)


if __name__ == "__main__":
    main()
