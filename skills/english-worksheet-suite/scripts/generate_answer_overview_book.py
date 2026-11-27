#!/usr/bin/env python3
from __future__ import annotations

import json
import math
import re
import sys
from pathlib import Path


FRONTMATTER = """---
title: "英语基础语法测试卷答案总览"
fontsize: 10pt
geometry: landscape, margin=0.9cm
linestretch: 1.0
header-includes: |
  \\usepackage{array}
  \\usepackage{tabularx}
  \\usepackage{fancyhdr}
  \\usepackage{titlesec}
  \\usepackage[table]{xcolor}
---

"""

STYLE_SETUP = r"""
\definecolor{AnswerBlue}{HTML}{1F4E79}
\definecolor{AnswerBlueDark}{HTML}{173A5C}
\definecolor{AnswerInk}{HTML}{1E2933}
\definecolor{AnswerRule}{HTML}{C7D6E2}
\definecolor{AnswerSoft}{HTML}{EEF4F8}
\definecolor{AnswerSoftAlt}{HTML}{F7FAFC}
\setlength{\parindent}{0pt}
\setlength{\parskip}{0.26em}
\setlength{\tabcolsep}{3.0pt}
\renewcommand{\arraystretch}{1.18}
\pagestyle{fancy}
\fancyhf{}
\fancyhead[L]{\textcolor{AnswerBlue}{\small 英语基础语法测试卷答案总览}}
\fancyhead[R]{\textcolor{AnswerBlue}{\small \rightmark}}
\fancyfoot[C]{\textcolor{AnswerBlue}{\small \thepage}}
\renewcommand{\headrulewidth}{0.4pt}
\renewcommand{\headrule}{\hbox to\headwidth{\color{AnswerRule}\leaders\hrule height \headrulewidth\hfill}}
\renewcommand{\footrulewidth}{0pt}
"""


SET_RE = re.compile(r"（第(.+?)套）")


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


def set_sort_key(path: Path) -> int:
    name = path.stem
    match = SET_RE.search(name)
    if not match:
        return 10**9
    text = match.group(1)
    zh = {
        "零": 0,
        "一": 1,
        "二": 2,
        "两": 2,
        "三": 3,
        "四": 4,
        "五": 5,
        "六": 6,
        "七": 7,
        "八": 8,
        "九": 9,
    }
    try:
        return int(text)
    except Exception:
        if text == "十":
            return 10
        if "十" in text:
            left, _, right = text.partition("十")
            tens = zh.get(left, 1) if left else 1
            ones = zh.get(right, 0) if right else 0
            return tens * 10 + ones
        return zh.get(text, 10**9)


def collect_answers(data: dict) -> tuple[list[tuple[int, str]], list[tuple[int, str]]]:
    mcq_answers: list[tuple[int, str]] = []
    either_or_texts: list[str] = []

    for point in data["knowledge_points"]:
        for item in point["mcq"]:
            mcq_answers.append(answer_letter(item["answer_index"]))
    for point in data["knowledge_points"]:
        for item in point["either_or"]:
            answer = item["answer_text"].strip()
            if not answer:
                raise ValueError("empty either-or answer")
            either_or_texts.append(answer)

    mcq = [(index, value) for index, value in enumerate(mcq_answers, start=1)]
    either_start = len(mcq) + 1
    either_or = [(either_start + offset, value) for offset, value in enumerate(either_or_texts)]
    return mcq, either_or


def chunked(entries: list[tuple[int, str]], columns: int) -> list[list[tuple[int, str]]]:
    return [entries[i : i + columns] for i in range(0, len(entries), columns)]


def mcq_columns(count: int) -> int:
    return min(15, max(10, math.ceil(count / 5)))


def either_columns(count: int) -> int:
    return min(6, max(4, math.ceil(count / 10)))


def pad_cells(cells: list[str], columns: int) -> list[str]:
    if len(cells) < columns:
        cells.extend(["~"] * (columns - len(cells)))
    return cells


def make_mcq_table(entries: list[tuple[int, str]]) -> str:
    columns = mcq_columns(len(entries))
    spec = "@{}" + (" >{\\centering\\arraybackslash}X" * columns) + "@{}"
    lines = [r"{\small\color{AnswerInk}", rf"\noindent\begin{{tabularx}}{{\linewidth}}{{{spec}}}"]
    for chunk in chunked(entries, columns):
        cells = [
            rf"\textcolor{{AnswerBlue}}{{\textbf{{{no}}}}}\,\,{latex_escape(answer)}"
            for no, answer in chunk
        ]
        lines.append(" & ".join(pad_cells(cells, columns)) + r" \\")
    lines.append(r"\end{tabularx}")
    lines.append("}")
    return "\n".join(lines)


def make_either_table(entries: list[tuple[int, str]]) -> str:
    columns = either_columns(len(entries))
    spec = "@{}" + (" >{\\raggedright\\arraybackslash}X" * columns) + "@{}"
    lines = [r"{\small\color{AnswerInk}", rf"\noindent\begin{{tabularx}}{{\linewidth}}{{{spec}}}"]
    for chunk in chunked(entries, columns):
        cells = [
            rf"\textcolor{{AnswerBlue}}{{\textbf{{{no}.}}}} {latex_escape(answer)}"
            for no, answer in chunk
        ]
        lines.append(" & ".join(pad_cells(cells, columns)) + r" \\")
    lines.append(r"\end{tabularx}")
    lines.append("}")
    return "\n".join(lines)


def render_page_header(set_label: str, mcq_count: int, either_count: int) -> str:
    total = mcq_count + either_count
    summary = f"共 {total} 题  ·  单项选择 {mcq_count} 题  ·  二选一 {either_count} 题"
    return (
        rf"\markright{{{set_label}}}" "\n"
        r"\vspace*{0.2em}" "\n"
        r"\begin{center}" "\n"
        rf"{{\fontsize{{23pt}}{{25pt}}\selectfont\bfseries\textcolor{{AnswerBlueDark}}{{{set_label}}}}}" "\n"
        r"\vspace{0.35em}" "\n"
        r"{\large\textcolor{AnswerBlue}{答案总览}}" "\n"
        r"\vspace{0.5em}" "\n"
        rf"{{\normalsize\textcolor{{AnswerInk}}{{{summary}}}}}" "\n"
        r"\end{center}" "\n"
        r"\vspace{0.2em}" "\n"
        r"\noindent\color{AnswerRule}\rule{\linewidth}{0.6pt}" "\n"
        r"\vspace{0.55em}" "\n"
    )


def render_block_title(title: str, start_no: int, end_no: int) -> str:
    return (
        r"\noindent"
        rf"{{\large\bfseries\textcolor{{AnswerBlueDark}}{{{title}}}}}"
        r"\hfill"
        rf"{{\normalsize\textcolor{{AnswerBlue}}{{{start_no}-{end_no}}}}}"
        "\n"
        r"\vspace{0.15em}" "\n"
        r"\noindent\color{AnswerRule}\rule{\linewidth}{0.35pt}" "\n"
        r"\vspace{0.25em}" "\n"
    )


def render_set_page(set_label: str, mcq: list[tuple[int, str]], either_or: list[tuple[int, str]]) -> str:
    lines = [render_page_header(set_label, len(mcq), len(either_or))]
    lines.append(render_block_title("单项选择题答案", 1, len(mcq)))
    lines.append(make_mcq_table(mcq))
    lines.append("\n\n")
    lines.append(render_block_title("二选一选择题答案", len(mcq) + 1, len(mcq) + len(either_or)))
    lines.append(make_either_table(either_or))
    lines.append("\n")
    return "\n".join(lines)


def build_book(data_dir: Path) -> str:
    files = sorted(data_dir.glob("*.json"), key=set_sort_key)
    lines = [FRONTMATTER, STYLE_SETUP, "\n# 英语基础语法测试卷答案总览\n"]
    for index, path in enumerate(files):
        data = json.loads(path.read_text(encoding="utf-8"))
        mcq, either_or = collect_answers(data)
        set_label = data["title"].replace("英语基础语法测试卷（", "").replace("）", "")
        lines.append(render_set_page(set_label, mcq, either_or))
        if index != len(files) - 1:
            lines.append(r"\newpage")
            lines.append("")
    return "\n".join(lines) + "\n"


def main() -> int:
    if len(sys.argv) not in {2, 3}:
        print("usage: generate_answer_overview_book.py <output.md> [data-dir]", file=sys.stderr)
        return 1

    output = Path(sys.argv[1])
    data_dir = Path(sys.argv[2]) if len(sys.argv) == 3 else Path.cwd() / "worksheet-data"
    output.write_text(build_book(data_dir), encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
