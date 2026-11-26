#!/usr/bin/env python3
"""Writes res/font/inter.ttf, Zap's one font, from Inter as its authors publish it.

Inter (SIL OFL, fonts/OFL-Inter.txt) has what Zap asks of a font: its own bitcoin sign, Cyrillic and a slashed zero.
As published it is 856 KB with every weight and script, and its zero is slashed only where an app asks for that,
which White Wallet's design gives a brand no way to do. So this cuts it to what Zap uses and makes the slash the
zero's own shape:

- weights 400 to 700 (res/font/brand_font_*.xml), both optical sizes kept (text and display);
- Latin with its extensions, Cyrillic, punctuation and the currency signs;
- "0" drawn as Inter's slashed zero, everywhere.

The source is Inter[opsz,wght].ttf, version 4.001, from https://github.com/google/fonts (ofl/inter), sha256
29160a80ff49ddcab2c97711247e08b1fab27a484a329ce8b813d820dc559031. Needs fonttools (`pip install fonttools`). Run it
after a new Inter or a change to what Zap needs: `python3 dev/font.py path/to/Inter[opsz,wght].ttf`.
"""
import hashlib
import os
import sys
import tempfile

from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

SOURCE_SHA256 = "29160a80ff49ddcab2c97711247e08b1fab27a484a329ce8b813d820dc559031"
WEIGHTS = (400, 700)
SLASHED_ZERO = "zero.slash"


def span(first, last):
    return list(range(first, last + 1))


CHARACTERS = (
    span(0x20, 0x7E)  # Basic Latin
    + span(0xA0, 0x17F)  # Latin-1, Latin Extended-A
    + span(0x400, 0x4FF)  # Cyrillic
    + span(0x2000, 0x206F)  # punctuation: dashes, quotes, the narrow space between thousands
    + span(0x20A0, 0x20BF)  # currency signs, the bitcoin sign last
    + [0x1E9E, 0x2122, 0x2190, 0x2191, 0x2192, 0x2193, 0x2212, 0x2248, 0x2260, 0x2264, 0x2265, 0x25CF, 0x2713]
)


def main(source):
    with open(source, "rb") as file:
        found = hashlib.sha256(file.read()).hexdigest()
    if found != SOURCE_SHA256:
        sys.exit(f"{source} is not the Inter this was written for (sha256 {found}); check the result, then update SOURCE_SHA256")
    target = os.path.join(os.path.dirname(__file__), "..", "res", "font", "inter.ttf")

    # The subsetter wants a font as read from a file, so the narrowed weights go through one.
    with tempfile.TemporaryDirectory() as directory:
        narrowed = os.path.join(directory, "narrowed.ttf")
        instancer.instantiateVariableFont(TTFont(source), {"wght": WEIGHTS}).save(narrowed)
        font = TTFont(narrowed)

        # Before the cut, so the slashed zero is a character's glyph and stays.
        for table in font["cmap"].tables:
            if ord("0") in table.cmap:
                table.cmap[ord("0")] = SLASHED_ZERO

        options = subset.Options()
        options.layout_features = ["*"]
        options.name_IDs = ["*"]
        options.notdef_outline = True
        subsetter = subset.Subsetter(options)
        subsetter.populate(unicodes=CHARACTERS)
        subsetter.subset(font)

        # Checked here: once saved, the glyphs have lost their names.
        characters = font.getBestCmap()
        missing = [f"U+{code:04X}" for code in (0x20BF, 0x1E9E, 0x416, 0xDF) if code not in characters]
        if missing or characters[ord("0")] != SLASHED_ZERO:
            sys.exit(f"The result is wrong: missing {missing}, zero is {characters[ord('0')]}")
        font.save(target)
    print(f"{os.path.normpath(target)}: {os.path.getsize(target) // 1024} KB, {len(characters)} characters")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    main(sys.argv[1])
