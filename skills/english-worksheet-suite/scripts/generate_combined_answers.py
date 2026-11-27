#!/usr/bin/env python3
from __future__ import annotations

import json
import re
import sys
from pathlib import Path


FRONTMATTER = """---
title: "{title}"
fontsize: 11pt
geometry: margin=1.65cm
linestretch: 1.22
---

"""


ZH_NUMBERS = {
    "一": 1,
    "二": 2,
    "三": 3,
    "四": 4,
    "五": 5,
    "六": 6,
    "七": 7,
    "八": 8,
    "九": 9,
    "十": 10,
}


def set_sort_key(path: Path) -> int:
    data = json.loads(path.read_text(encoding="utf-8"))
    label = str(data.get("set_label") or data.get("title") or path.stem)
    match = re.search(r"第?([一二三四五六七八九十]+)套", label)
    if not match:
        return 10**9
    text = match.group(1)
    if text == "十":
        return 10
    if "十" in text:
        left, _, right = text.partition("十")
        tens = ZH_NUMBERS.get(left, 1) if left else 1
        ones = ZH_NUMBERS.get(right, 0) if right else 0
        return tens * 10 + ones
    return ZH_NUMBERS.get(text, 10**9)


def answer_sentence(item: dict) -> str:
    if item.get("answer_sentence"):
        return item["answer_sentence"].strip()
    return str(item.get("answer_text", "")).strip()


def render_knowledge_points(data: dict) -> str:
    lines: list[str] = []
    qno = 1
    lines.append("### 一、单项选择题答案\n\n")
    for point in data["knowledge_points"]:
        lines.append(f"#### {point['point_number']}. {point['title']}\n\n")
        for item in point["mcq"]:
            lines.append(f"{qno}. {answer_sentence(item)}\n\n")
            qno += 1

    lines.append("### 二、二选一选择题答案\n\n")
    for point in data["knowledge_points"]:
        lines.append(f"#### {point['point_number']}. {point['title']}\n\n")
        for item in point["either_or"]:
            lines.append(f"{qno}. {answer_sentence(item)}\n\n")
            qno += 1
    return "".join(lines)


def render(data_dir: Path, title: str) -> str:
    files = sorted(data_dir.glob("*.json"), key=set_sort_key)
    if not files:
        raise ValueError(f"no worksheet json files found in {data_dir}")

    lines = [FRONTMATTER.format(title=title)]
    lines.append(f"# {title}\n\n")
    for index, path in enumerate(files):
        data = json.loads(path.read_text(encoding="utf-8"))
        set_label = data.get("set_label") or path.stem
        lines.append(f"## {set_label}\n\n")
        lines.append(render_knowledge_points(data))
        if index != len(files) - 1:
            lines.append("\n\\newpage\n\n")
    return "".join(lines)


def main() -> int:
    if len(sys.argv) != 3:
        print("usage: generate_combined_answers.py <data-dir> <output.md>", file=sys.stderr)
        return 1
    data_dir = Path(sys.argv[1])
    output = Path(sys.argv[2])
    title = output.stem
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(render(data_dir, title), encoding="utf-8")
    print(output)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
