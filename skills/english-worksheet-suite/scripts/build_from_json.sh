#!/bin/bash
set -euo pipefail

if [[ $# -ne 1 ]]; then
  echo "usage: $0 <worksheet-json>" >&2
  exit 1
fi

json_file="$1"
json_dir="$(cd "$(dirname "$json_file")" && pwd)"
json_base="$(basename "$json_file" .json)"
workdir="${PWD}"
script_dir="$(cd "$(dirname "$0")" && pwd)"

question_md="$workdir/${json_base}.md"
answer_md="$workdir/${json_base/）/·答案版）}.md"
overview_md="$workdir/${json_base/）/·答案总览）}.md"
pdf_template="$(
  python3 - "$json_file" <<'PY'
import json
import sys
from pathlib import Path

data = json.loads(Path(sys.argv[1]).read_text(encoding="utf-8"))
rendering = data.get("rendering", {})
template = rendering.get("template")
subject = data.get("subject", {})
subject_code = subject.get("code") if isinstance(subject, dict) else subject
if not template:
    template = "math_worksheet_style" if subject_code == "math" else "worksheet_style"
print(template)
PY
)"

python3 "$script_dir/generate_worksheet.py" "$json_file" "$question_md" "$answer_md"
python3 "$script_dir/generate_answer_overview.py" "$json_file" "$overview_md"
PDF_TEMPLATE="$pdf_template" bash "$script_dir/render_pdf.sh" "$question_md"
PDF_TEMPLATE="$pdf_template" bash "$script_dir/render_pdf.sh" "$answer_md"
PDF_TEMPLATE="$pdf_template" bash "$script_dir/render_pdf.sh" "$overview_md"

echo "$question_md"
echo "${question_md%.md}.pdf"
echo "$answer_md"
echo "${answer_md%.md}.pdf"
echo "$overview_md"
echo "${overview_md%.md}.pdf"
