#!/usr/bin/env python3
from __future__ import annotations

import json
import re
import sys
from pathlib import Path


HEADING_RE = re.compile(r"^###\s+(\d+)\.\s+(.*)$")
MCQ_Q_RE = re.compile(r"^(\d+)\.\s+(.*)$")
EITHER_Q_RE = re.compile(r"^(\d+)\.\s+(.*)$")
OPT_MACRO_RE = re.compile(r"\\worksheetoptions\{(.*)\}\{(.*)\}\{(.*)\}\{(.*)\}")
CHOICE_RE = re.compile(r"\(([^()]+)\)")
TITLE_RE = re.compile(r'^title:\s*"([^"]+)"')

MANUAL_OVERRIDES = {
    ("英语基础语法测试卷（第三套）", 1): {
        "options": ["find out", "look for", "find", "read"]
    }
}


def normalize(text: str) -> str:
    text = text.replace("’", "'").replace("“", '"').replace("”", '"')
    text = re.sub(r"\s+", " ", text.strip())
    text = text.replace(" .", ".").replace(" ,", ",").replace(" ?", "?").replace(" !", "!")
    text = re.sub(r"\ba ([aeiouAEIOU])", r"an \1", text)
    text = re.sub(r"\bA ([aeiouAEIOU])", r"An \1", text)
    return text


def normalize_option_text(text: str) -> str:
    text = text.replace(";", " ")
    text = re.sub(r"\s+", " ", text).strip()
    return "" if text == "/" else text


def candidate_in_sentence(candidate: str, sentence: str) -> bool:
    parts = candidate.split()
    if not parts:
        return False
    if len(parts) == 1:
        pattern = re.compile(rf"(?<![A-Za-z]){re.escape(candidate)}(?![A-Za-z])", re.IGNORECASE)
        return bool(pattern.search(sentence))
    start = 0
    for part in parts:
        pattern = re.compile(rf"(?<![A-Za-z]){re.escape(part)}(?![A-Za-z])", re.IGNORECASE)
        match = pattern.search(sentence, start)
        if not match:
            return False
        start = match.end()
    return True


def split_heading(line: str) -> tuple[int, str] | None:
    m = HEADING_RE.match(line.strip())
    if not m:
        return None
    return int(m.group(1)), m.group(2).strip()


def parse_title(text: str) -> str:
    for line in text.splitlines():
        m = TITLE_RE.match(line.strip())
        if m:
            return m.group(1)
    raise ValueError("frontmatter title not found")


def parse_question_markdown(text: str) -> tuple[str, list[dict]]:
    title = parse_title(text)
    lines = text.splitlines()
    points: list[dict] = []
    points_by_number: dict[int, dict] = {}
    current: dict | None = None
    section = None
    i = 0
    while i < len(lines):
        line = lines[i].rstrip()
        if line == "## 一、单项选择题":
            section = "mcq"
            i += 1
            continue
        if line == "## 二、二选一选择题":
            section = "either_or"
            i += 1
            continue

        heading = split_heading(line)
        if heading:
            point_number, point_title = heading
            current = points_by_number.get(point_number)
            if current is None:
                current = {
                    "point_number": point_number,
                    "title": point_title,
                    "mcq": [],
                    "either_or": []
                }
                points_by_number[point_number] = current
                points.append(current)
            i += 1
            continue

        if current is None or section is None:
            i += 1
            continue

        qmatch = MCQ_Q_RE.match(line)
        if section == "mcq" and qmatch:
            number = int(qmatch.group(1))
            question = qmatch.group(2).strip()
            j = i + 1
            while j < len(lines) and not lines[j].strip():
                j += 1
            mm = OPT_MACRO_RE.search(lines[j].strip()) if j < len(lines) else None
            if not mm:
                raise ValueError(f"worksheetoptions not found after MCQ {number}")
            current["mcq"].append({
                "number": number,
                "question": question,
                "options": [normalize_option_text(mm.group(k)) for k in range(1, 5)]
            })
            i = j + 1
            continue

        if section == "either_or" and qmatch:
            number = int(qmatch.group(1))
            question = qmatch.group(2).strip()
            cm = CHOICE_RE.search(question)
            if not cm:
                raise ValueError(f"choices not found in either-or {number}")
            choices = [part.strip() for part in cm.group(1).split("/") if part.strip()]
            if len(choices) != 2:
                raise ValueError(f"expected 2 choices in either-or {number}")
            current["either_or"].append({
                "number": number,
                "question": question,
                "choices": choices
            })
            i += 1
            continue

        i += 1

    return title, points


def parse_answer_markdown(text: str) -> tuple[dict[int, str], dict[int, str]]:
    mcq_answers: dict[int, str] = {}
    either_answers: dict[int, str] = {}
    section = None
    for raw in text.splitlines():
        line = raw.strip()
        if line == "## 一、单项选择题答案":
            section = "mcq"
            continue
        if line == "## 二、二选一选择题答案":
            section = "either_or"
            continue
        m = re.match(r"^(\d+)\.\s+(.*)$", line)
        if not m or section is None:
            continue
        number = int(m.group(1))
        sentence = m.group(2).strip()
        if section == "mcq":
            mcq_answers[number] = sentence
        else:
            either_answers[number] = sentence
    return mcq_answers, either_answers


def fill_blank(question: str, option: str) -> str:
    blank_count = question.count("______")
    if blank_count <= 1:
        return question.replace("______", option)
    parts = option.split()
    if len(parts) == blank_count:
        built = question
        for part in parts:
            built = built.replace("______", part, 1)
        return built
    if blank_count == 2 and len(parts) >= 2:
        built = question.replace("______", parts[0], 1)
        built = built.replace("______", " ".join(parts[1:]), 1)
        return built
    return question.replace("______", option)


def fill_choice(question: str, choice: str) -> str:
    return CHOICE_RE.sub(choice, question, count=1)


def infer_answer_index(question: str, candidates: list[str], answer_sentence: str, filler) -> tuple[int, str]:
    norm_answer = normalize(answer_sentence)
    matches = []
    for idx, candidate in enumerate(candidates):
        built = normalize(filler(question, candidate))
        if built == norm_answer:
            matches.append((idx, candidate))
    if len(matches) == 1:
        return matches[0]
    token_matches = []
    for idx, candidate in enumerate(candidates):
        if candidate_in_sentence(candidate, answer_sentence):
            token_matches.append((idx, candidate))
    if len(token_matches) == 1:
        return token_matches[0]
    if token_matches:
        max_len = max(len(candidate) for _, candidate in token_matches)
        longest = [pair for pair in token_matches if len(pair[1]) == max_len]
        if len(longest) == 1:
            return longest[0]
    raise ValueError(f"cannot infer answer for question={question!r}, answer={answer_sentence!r}")


def build_json(title: str, points: list[dict], mcq_answers: dict[int, str], either_answers: dict[int, str]) -> dict:
    set_label = title.replace("英语基础语法测试卷（", "").replace("）", "")
    for point in points:
        for item in point["mcq"]:
            override = MANUAL_OVERRIDES.get((title, item["number"]))
            if override:
                item.update(override)
            answer_sentence = mcq_answers[item["number"]]
            idx, answer_text = infer_answer_index(item["question"], item["options"], answer_sentence, fill_blank)
            item["answer_index"] = idx
            item["answer_text"] = answer_text
            item["answer_sentence"] = answer_sentence
        for item in point["either_or"]:
            answer_sentence = either_answers[item["number"]]
            idx, answer_text = infer_answer_index(item["question"], item["choices"], answer_sentence, fill_choice)
            item["answer_index"] = idx
            item["answer_text"] = answer_text
            item["answer_sentence"] = answer_sentence
    return {
        "schema_version": "1.0",
        "title": title,
        "set_label": set_label,
        "rendering": {
            "fontsize": "11pt",
            "geometry": "margin=1.65cm",
            "linestretch": 1.28,
            "option_layout": "two_per_line"
        },
        "generation_rules": {
            "mcq_option_order": "fixed_within_knowledge_point",
            "notes": "Keep option ordering stable within each knowledge point; do not rotate correct-answer positions just for variation."
        },
        "knowledge_points": points
    }


def main() -> int:
    if len(sys.argv) != 4:
        print("usage: migrate_markdown_to_json.py <question.md> <answer.md> <output.json>", file=sys.stderr)
        return 1

    question_md = Path(sys.argv[1]).read_text(encoding="utf-8")
    answer_md = Path(sys.argv[2]).read_text(encoding="utf-8")
    out = Path(sys.argv[3])

    title, points = parse_question_markdown(question_md)
    mcq_answers, either_answers = parse_answer_markdown(answer_md)
    data = build_json(title, points, mcq_answers, either_answers)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
