#!/usr/bin/env python3
from __future__ import annotations

import json
import math
import sys
from pathlib import Path


FRONTMATTER = """---
title: "{title}"
fontsize: 11pt
geometry: landscape, margin=1cm
linestretch: 1.0
header-includes:
  - \\usepackage{{array}}
  - \\usepackage[table]{{xcolor}}
  - \\setlength{{\\tabcolsep}}{{2pt}}
  - \\renewcommand{{\\arraystretch}}{{1.08}}
  - \\pagestyle{{empty}}
---

"""


def answer_suffix_title(title: str, suffix: str) -> str:
    if title.endswith("）"):
        return f"{title[:-1]}·{suffix}）"
    return f"{title}（{suffix}）"


def latex_escape(text: str) -> str:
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
    text = text.replace("∠", r"$\angle$")
    text = text.replace("△", r"$\triangle$")
    return text


def answer_letter(index: int) -> str:
    letters = "ABCD"
    if index < 0 or index >= len(letters):
        raise ValueError(f"invalid mcq answer index: {index}")
    return letters[index]


def item_type(item: dict) -> str:
    if item.get("type"):
        return item["type"]
    if "options" in item:
        return "mcq"
    if "choices" in item:
        return "either_or"
    return "short_answer"


def item_answer(item: dict) -> str:
    if item_type(item) == "mcq" and "answer_index" in item:
        return answer_letter(item["answer_index"])
    answer = item.get("answer_text", "").strip()
    if not answer:
        raise ValueError(f"empty answer at question {item.get('number', '?')}")
    return answer


def collect_answers(data: dict) -> list[tuple[int, str]]:
    entries: list[tuple[int, str]] = []

    if "sections" in data:
        qno = 1
        for section in data["sections"]:
            for item in section["items"]:
                entries.append((qno, item_answer(item)))
                qno += 1
        return entries

    mcq_answers: list[str] = []
    either_or_answers: list[str] = []
    for point in data["knowledge_points"]:
        for item in point["mcq"]:
            mcq_answers.append(answer_letter(item["answer_index"]))
    for point in data["knowledge_points"]:
        for item in point["either_or"]:
            answer = item["answer_text"].strip()
            if not answer:
                raise ValueError("empty either-or answer")
            either_or_answers.append(answer)

    qno = 1
    for answer in mcq_answers + either_or_answers:
        entries.append((qno, answer))
        qno += 1
    return entries


def make_table(entries: list[tuple[int, str]]) -> str:
    total = len(entries)
    if total == 0:
        raise ValueError("no answers found")

    columns = min(12, max(8, math.ceil(total / 10)))
    cell_width = 22.0 / columns
    spec = f">{{\\centering\\arraybackslash}}p{{{cell_width:.2f}cm}}"
    table_spec = "|" + "|".join([spec] * columns) + "|"

    rows: list[str] = []
    for start in range(0, total, columns):
        chunk = entries[start : start + columns]
        cells = [f"\\textbf{{{no}}}\\,{latex_escape(answer)}" for no, answer in chunk]
        if len(cells) < columns:
            cells.extend(["~"] * (columns - len(cells)))
        rows.append(" & ".join(cells) + r" \\ \hline")

    lines = [r"\small", ""]
    lines.append(rf"\noindent\begin{{tabular}}{{{table_spec}}}")
    lines.append(r"\hline")
    lines.extend(rows)
    lines.append(r"\end{tabular}")
    lines.append(r"\normalsize")
    return "\n".join(lines)


def render(data: dict) -> str:
    title = answer_suffix_title(data["title"], "答案总览")
    entries = collect_answers(data)
    lines = [FRONTMATTER.format(title=title)]
    lines.append(f"# {title}\n\n")
    lines.append(make_table(entries))
    lines.append("\n")
    return "".join(lines)


def main() -> int:
    if len(sys.argv) != 3:
        print("usage: generate_answer_overview.py <input.json> <output.md>", file=sys.stderr)
        return 1

    src = Path(sys.argv[1])
    out = Path(sys.argv[2])

    data = json.loads(src.read_text(encoding="utf-8"))
    out.write_text(render(data), encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
