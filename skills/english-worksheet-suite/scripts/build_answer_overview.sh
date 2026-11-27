#!/bin/bash
set -euo pipefail

if [[ $# -ne 0 ]]; then
  echo "usage: $0" >&2
  exit 1
fi

script_dir="$(cd "$(dirname "$0")" && pwd)"
workdir="${PWD}"
output_dir="${WORKSHEET_OUTPUT_DIR:-$workdir/outputs/worksheets/english/grammar}"
mkdir -p "$output_dir"

output_md="$output_dir/英语基础语法测试卷答案总览.md"

python3 "$script_dir/generate_answer_overview_book.py" "$output_md" "$workdir/worksheet-data"
bash "$script_dir/render_pdf.sh" "$output_md"

echo "$output_md"
echo "${output_md%.md}.pdf"
