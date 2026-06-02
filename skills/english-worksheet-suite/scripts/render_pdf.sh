#!/bin/bash
set -euo pipefail

if [[ $# -ne 1 ]]; then
  echo "usage: $0 <markdown-file>" >&2
  exit 1
fi

input="$1"
output="${input%.md}.pdf"
script_dir="$(cd "$(dirname "$0")" && pwd)"
template="${PDF_TEMPLATE:-worksheet_style}"
style_file="$script_dir/../templates/${template%.tex}.tex"

if [[ ! -f "$style_file" ]]; then
  echo "PDF template not found: $style_file" >&2
  exit 66
fi

renderer="${PDF_RENDERER:-pandoc}"
cjk_font="${CJK_MAIN_FONT:-Songti SC}"

case "$renderer" in
  pandoc)
    input_dir="$(cd "$(dirname "$input")" && pwd)"
    pandoc "$input" \
      -o "$output" \
      --pdf-engine=xelatex \
      --resource-path="$input_dir:${PWD}" \
      --include-in-header="$style_file" \
      -V CJKmainfont="$cjk_font"
    ;;
  mdtopdf)
    mdtopdf_root="${MDTOOL_ROOT:-/Users/zephyrsui/Developer/mdtopdf}"
    mdtopdf_bin="$mdtopdf_root/bin/md2pdf"
    mdtopdf_profile="${MDTOOL_PROFILE:-worksheet}"
    if [[ ! -x "$mdtopdf_bin" ]]; then
      echo "mdtopdf executable not found: $mdtopdf_bin" >&2
      exit 66
    fi
    "$mdtopdf_bin" \
      -p "$mdtopdf_profile" \
      -o "$output" \
      "$input" \
      -- --include-in-header "$style_file"
    ;;
  *)
    echo "Unknown PDF_RENDERER: $renderer" >&2
    echo "Supported renderers: pandoc, mdtopdf" >&2
    exit 64
    ;;
esac
