#!/usr/bin/env python3
import argparse
import pathlib
import re


ARABIC_RE = re.compile(r"第(\d+)套")
CHINESE_RE = re.compile(r"第([零一二三四五六七八九十两]+)套")


def chinese_to_int(text: str) -> int:
    mapping = {"零": 0, "一": 1, "二": 2, "两": 2, "三": 3, "四": 4, "五": 5, "六": 6, "七": 7, "八": 8, "九": 9}
    if text == "十":
        return 10
    if "十" not in text:
        return mapping[text]
    left, _, right = text.partition("十")
    tens = mapping[left] if left else 1
    ones = mapping[right] if right else 0
    return tens * 10 + ones


def int_to_chinese(num: int) -> str:
    digits = "零一二三四五六七八九"
    if num <= 10:
        if num == 10:
            return "十"
        return digits[num]
    if num < 20:
        return "十" + digits[num % 10]
    tens, ones = divmod(num, 10)
    if ones == 0:
        return digits[tens] + "十"
    return digits[tens] + "十" + digits[ones]


def extract_set_number(name: str) -> int | None:
    arabic = ARABIC_RE.search(name)
    if arabic:
        return int(arabic.group(1))
    chinese = CHINESE_RE.search(name)
    if chinese:
        return chinese_to_int(chinese.group(1))
    return None


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dir", default=".")
    parser.add_argument("--format", choices=["number", "label"], default="label")
    args = parser.parse_args()

    max_num = 0
    for path in pathlib.Path(args.dir).iterdir():
      if not path.is_file():
        continue
      if path.suffix not in {".md", ".pdf"}:
        continue
      found = extract_set_number(path.name)
      if found and found > max_num:
        max_num = found

    next_num = max_num + 1
    if args.format == "number":
      print(next_num)
    else:
      print(f"第{int_to_chinese(next_num)}套")


if __name__ == "__main__":
    main()
