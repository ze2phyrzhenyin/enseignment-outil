#!/usr/bin/env python3
from __future__ import annotations

import re
import sys
from pathlib import Path


QUESTION_RE = re.compile(r"^(\s*)(\d+)\.\s+(.*?)(?:\s{2,})?$")
OPTION_RE = re.compile(r"^\s*([ABCD])\.\s+(.*?)(?:\s{2,})?$")


def escape_tex(text: str) -> str:
    replacements = {
        "\\": r"\textbackslash{}",
        "{": r"\{",
        "}": r"\}",
        "&": r"\&",
        "%": r"\%",
        "$": r"\$",
        "#": r"\#",
        "_": r"\_",
    }
    for src, dst in replacements.items():
        text = text.replace(src, dst)
    return text.strip()


def reformat_lines(lines: list[str]) -> list[str]:
    out: list[str] = []
    i = 0
    while i < len(lines):
        line = lines[i]
        match = QUESTION_RE.match(line.rstrip("\n"))
        if not match:
            out.append(line)
            i += 1
            continue

        indent, number, question = match.groups()
        if i + 4 >= len(lines):
            out.append(f"{indent}{number}. {question.strip()}\n")
            i += 1
            continue

        option_matches = [OPTION_RE.match(lines[i + offset].rstrip("\n")) for offset in range(1, 5)]
        if not all(option_matches):
            out.append(f"{indent}{number}. {question.strip()}\n")
            i += 1
            continue

        options = {m.group(1): escape_tex(m.group(2)) for m in option_matches if m}
        if sorted(options) != ["A", "B", "C", "D"]:
            out.append(f"{indent}{number}. {question.strip()}\n")
            i += 1
            continue

        inner = indent + "   "
        out.append(f"{indent}{number}. {question.strip()}\n")
        out.append("\n")
        out.append(
            f"{inner}\\worksheetoptions{{{options['A']}}}{{{options['B']}}}{{{options['C']}}}{{{options['D']}}}\n"
        )
        out.append("\n")
        i += 5
    return out


def main() -> int:
    if len(sys.argv) < 2:
        print("usage: reformat_question_layout.py <markdown-file> [...]", file=sys.stderr)
        return 1

    for arg in sys.argv[1:]:
        path = Path(arg)
        text = path.read_text(encoding="utf-8").splitlines(keepends=True)
        path.write_text("".join(reformat_lines(text)), encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
