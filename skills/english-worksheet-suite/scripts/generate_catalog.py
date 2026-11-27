#!/usr/bin/env python3
from __future__ import annotations

import json
import subprocess
import sys
from pathlib import Path


FRONTMATTER = """---
title: "英语基础语法测试卷总览"
fontsize: 11pt
geometry: margin=1.65cm
linestretch: 1.26
---

"""


def pdf_pages(pdf_path: Path) -> str:
    try:
        proc = subprocess.run(
            [
                "gs",
                "-q",
                "-dNOSAFER",
                "-dNODISPLAY",
                "-c",
                f"({pdf_path}) (r) file runpdfbegin pdfpagecount = quit",
            ],
            check=True,
            capture_output=True,
            text=True,
        )
        line = proc.stdout.strip()
        return line if line else "未知"
    except Exception:
        return "未知"


def set_sort_key(path: Path) -> int:
    name = path.stem
    start = name.find("（第")
    end = name.find("套）")
    if start == -1 or end == -1:
        return 10**9
    number_text = name[start + 2 : end]
    zh = {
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
    if number_text.startswith("第"):
        number_text = number_text[1:]
    try:
        return int(number_text)
    except Exception:
        total = 0
        if number_text == "十":
            return 10
        if "十" in number_text:
            left, _, right = number_text.partition("十")
            total += zh.get(left, 1) * 10 if left else 10
            total += zh.get(right, 0) if right else 0
            return total
        return zh.get(number_text, 10**9)


def title_front(path: Path) -> str:
    obj = json.loads(path.read_text(encoding="utf-8"))
    return obj["title"]


def build_catalog(base_dir: Path, data_dir: Path) -> str:
    files = sorted(
        [p for p in data_dir.glob("*.json") if "第九套" not in p.name],
        key=set_sort_key,
    )
    lines = [FRONTMATTER]
    lines.append("# 英语基础语法测试卷总览\n\n")
    lines.append("## 汇总统计\n\n")

    total_points = 0
    total_questions = 0
    total_pages = 0
    page_known = True
    rows = []

    for path in files:
        obj = json.loads(path.read_text(encoding="utf-8"))
        points = obj["knowledge_points"]
        point_count = len(points)
        question_count = point_count * 10
        first_no = points[0]["point_number"]
        last_no = points[-1]["point_number"]
        pdf_path = base_dir / f"{obj['title']}.pdf"
        pages = pdf_pages(pdf_path)
        if pages.isdigit():
            total_pages += int(pages)
        else:
            page_known = False
        total_points += point_count
        total_questions += question_count
        rows.append((obj["title"], point_count, question_count, pages, first_no, last_no, points))

    lines.append(f"- 套数：`{len(rows)}`\n")
    lines.append(f"- 知识点总数：`{total_points}`\n")
    lines.append(f"- 题目总数：`{total_questions}`\n")
    lines.append(f"- 页数总计：`{total_pages if page_known else '未知'}`\n\n")

    lines.append("## 各套详情\n\n")
    for title, point_count, question_count, pages, first_no, last_no, points in rows:
        lines.append(f"### {title}\n\n")
        lines.append(f"- 知识点数：`{point_count}`\n")
        lines.append(f"- 题目数：`{question_count}`\n")
        lines.append(f"- 页数：`{pages}`\n")
        lines.append(f"- 知识点编号范围：`{first_no}-{last_no}`\n")
        lines.append("- 知识点清单：\n")
        for point in points:
            lines.append(f"  {point['point_number']}. {point['title']}\n")
        lines.append("\n")

    return "".join(lines)


def main() -> int:
    if len(sys.argv) not in {2, 3}:
        print("usage: generate_catalog.py <output.md> [data-dir]", file=sys.stderr)
        return 1
    output = Path(sys.argv[1])
    base_dir = output.parent
    data_dir = Path(sys.argv[2]) if len(sys.argv) == 3 else Path.cwd() / "worksheet-data"
    output.write_text(build_catalog(base_dir, data_dir), encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
