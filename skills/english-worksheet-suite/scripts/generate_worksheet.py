#!/usr/bin/env python3
from __future__ import annotations

import json
import sys
from pathlib import Path


FRONTMATTER = """---
title: "{title}"
fontsize: {fontsize}
geometry: {geometry}
linestretch: {linestretch}
---

"""


SUBJECT_NAMES = {
    "english": "英语",
    "math": "数学",
}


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


def answer_suffix_title(title: str, suffix: str) -> str:
    if title.endswith("）"):
        return f"{title[:-1]}·{suffix}）"
    return f"{title}（{suffix}）"


def subject_code(data: dict) -> str:
    subject = data.get("subject")
    if isinstance(subject, dict):
        return subject.get("code", "english")
    if isinstance(subject, str):
        return subject
    if data.get("title", "").startswith("数学"):
        return "math"
    return "english"


def subject_name(data: dict) -> str:
    subject = data.get("subject")
    if isinstance(subject, dict) and subject.get("name"):
        return subject["name"]
    return SUBJECT_NAMES.get(subject_code(data), subject_code(data))


def worksheet_name(data: dict) -> str:
    if data.get("worksheet_name"):
        return data["worksheet_name"]
    if "sections" in data:
        return data["title"]
    return "英语基础语法测试卷"


def answer_letter(index: int) -> str:
    letters = "ABCD"
    if index < 0 or index >= len(letters):
        raise ValueError(f"invalid answer index: {index}")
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
    qtype = item_type(item)
    if qtype == "mcq" and "answer_index" in item:
        return answer_letter(item["answer_index"])
    answer = str(item.get("answer_text", "")).strip()
    if not answer:
        raise ValueError(f"empty answer_text for item {item.get('number', '?')}")
    return answer


def item_answer_sentence(item: dict) -> str:
    if item.get("answer_sentence"):
        return item["answer_sentence"].strip()
    answer = item_answer(item)
    if item_type(item) == "mcq":
        return f"{answer}. {item.get('answer_text', '').strip()}".strip()
    return answer


def point_heading(point: dict) -> str:
    return f"{point['point_number']}. {point['title']}"


def frontmatter(data: dict, title: str) -> str:
    rendering = data.get("rendering", {})
    fontsize = rendering.get("fontsize", "11pt")
    geometry = rendering.get("geometry", "margin=1.65cm")
    linestretch = rendering.get("linestretch", 1.28)
    return FRONTMATTER.format(
        title=title,
        fontsize=fontsize,
        geometry=geometry,
        linestretch=linestretch,
    )


def raw_latex_block(source: str) -> str:
    return "```{=latex}\n" + source.strip() + "\n```\n\n"


def render_figure(figure: dict | None) -> str:
    if not figure:
        return ""

    figure_type = figure.get("type", "tikz")
    caption = figure.get("caption", "").strip()

    if figure_type == "image":
        path = figure["path"]
        width = figure.get("width", "0.72\\linewidth")
        caption_text = f" {caption}" if caption else ""
        return f"![{caption}]({path}){{ width={width} }}{caption_text}\n\n"

    if figure_type == "latex":
        source = figure["source"]
        return raw_latex_block(source)

    if figure_type != "tikz":
        raise ValueError(f"unsupported figure type: {figure_type}")

    source = figure["source"].strip()
    if "\\begin{tikzpicture}" not in source:
        source = "\\begin{tikzpicture}\n" + source + "\n\\end{tikzpicture}"

    lines = ["\\begin{worksheetfigure}", source]
    if caption:
        lines.append(f"\\worksheetcaption{{{latex_escape(caption)}}}")
    lines.append("\\end{worksheetfigure}")
    return raw_latex_block("\n".join(lines))


def render_options(options: list[str]) -> str:
    if len(options) == 4:
        opts = [latex_escape(x.strip()) for x in options]
        return f"   \\worksheetoptions{{{opts[0]}}}{{{opts[1]}}}{{{opts[2]}}}{{{opts[3]}}}\n\n"
    if len(options) == 2:
        opts = [latex_escape(x.strip()) for x in options]
        return f"   \\worksheettwooptions{{{opts[0]}}}{{{opts[1]}}}\n\n"
    lines = []
    for index, option in enumerate(options):
        label = chr(ord("A") + index)
        lines.append(f"   {label}. {latex_escape(option.strip())}\n\n")
    return "".join(lines)


def render_question_item(qno: int, item: dict) -> str:
    lines = [f"{qno}. {item['question'].strip()}\n\n"]
    lines.append(render_figure(item.get("figure")))

    qtype = item_type(item)
    if qtype == "mcq":
        lines.append(render_options(item["options"]))
    elif qtype == "either_or" and item.get("choices"):
        lines.append(render_options(item["choices"]))
    elif item.get("answer_space_lines"):
        lines.append(f"   \\worksheetanswerlines{{{int(item['answer_space_lines'])}}}\n\n")
    return "".join(lines)


def render_sections_question_version(data: dict) -> str:
    lines = [frontmatter(data, data["title"])]
    lines.append(f"# {worksheet_name(data)}\n\n")
    if data.get("subtitle"):
        lines.append(f"**{data['subtitle']}**\n\n")
    if data.get("instructions"):
        lines.append(f"{data['instructions'].strip()}\n\n")

    qno = 1
    for section in data["sections"]:
        lines.append(f"## {section['title']}\n\n")
        if section.get("instructions"):
            lines.append(f"{section['instructions'].strip()}\n\n")
        for item in section["items"]:
            lines.append(render_question_item(qno, item))
            qno += 1
    return "".join(lines)


def render_sections_answer_version(data: dict) -> str:
    answer_title = answer_suffix_title(data["title"], "答案版")
    lines = [frontmatter(data, answer_title)]
    lines.append(f"# {worksheet_name(data)}（答案版）\n\n")

    qno = 1
    for section in data["sections"]:
        lines.append(f"## {section['title']}\n\n")
        for item in section["items"]:
            lines.append(f"{qno}. {item_answer_sentence(item)}\n\n")
            qno += 1
    return "".join(lines)


def render_question_version(data: dict) -> str:
    if "sections" in data:
        return render_sections_question_version(data)

    lines = [frontmatter(data, data["title"])]
    lines.append(f"# {worksheet_name(data)}\n\n")
    lines.append("## 一、单项选择题\n\n每题只有一个正确答案。\n\n")
    qno = 1
    for point in data["knowledge_points"]:
        lines.append(f"### {point_heading(point)}\n\n")
        for item in point["mcq"]:
            lines.append(f"{qno}. {item['question'].strip()}\n\n")
            opts = [latex_escape(x.strip()) for x in item["options"]]
            lines.append(f"   \\worksheetoptions{{{opts[0]}}}{{{opts[1]}}}{{{opts[2]}}}{{{opts[3]}}}\n\n")
            qno += 1

    lines.append("## 二、二选一选择题\n\n从括号中选出正确答案。\n\n")
    for point in data["knowledge_points"]:
        lines.append(f"### {point_heading(point)}\n\n")
        for item in point["either_or"]:
            lines.append(f"{qno}. {item['question'].strip()}\n\n")
            qno += 1
    return "".join(lines)


def render_answer_version(data: dict) -> str:
    if "sections" in data:
        return render_sections_answer_version(data)

    answer_title = answer_suffix_title(data["title"], "答案版")
    lines = [frontmatter(data, answer_title)]
    lines.append(f"# {worksheet_name(data)}（答案版）\n\n")
    lines.append("## 一、单项选择题答案\n\n")
    qno = 1
    for point in data["knowledge_points"]:
        lines.append(f"### {point_heading(point)}\n\n")
        for item in point["mcq"]:
            lines.append(f"{qno}. {item['answer_sentence'].strip()}\n\n")
            qno += 1

    lines.append("## 二、二选一选择题答案\n\n")
    for point in data["knowledge_points"]:
        lines.append(f"### {point_heading(point)}\n\n")
        for item in point["either_or"]:
            lines.append(f"{qno}. {item['answer_sentence'].strip()}\n\n")
            qno += 1
    return "".join(lines)


def main() -> int:
    if len(sys.argv) != 4:
        print("usage: generate_worksheet.py <input.json> <question.md> <answer.md>", file=sys.stderr)
        return 1

    src = Path(sys.argv[1])
    question_out = Path(sys.argv[2])
    answer_out = Path(sys.argv[3])

    data = json.loads(src.read_text(encoding="utf-8"))
    question_out.write_text(render_question_version(data), encoding="utf-8")
    answer_out.write_text(render_answer_version(data), encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
