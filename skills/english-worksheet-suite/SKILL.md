---
name: english-worksheet-suite
description: Turn Chinese-organized English grammar knowledge-point text into a full worksheet set. Use when the user pastes OCR or整理后的知识点原文 and wants each knowledge point expanded into 5 multiple-choice questions plus 5 either-or questions, with Markdown and locally compiled PDFs, and automatic 第一套、第二套、第三套 numbering.
---

# English Worksheet Suite

Use this skill when the user provides raw knowledge-point text such as:

- `Do you / Are you`
- `some / any`
- `open / turn on`
- `how many / much / long / old / often`

The input is not yet a worksheet. Your job is to author the worksheet.

## Core task

For each knowledge point in the source text:

- write 5 four-option multiple-choice questions
- write 5 either-or questions

That is 10 questions per knowledge point, no more and no less.

## Output files

Create six deliverables for each set:

- `英语基础语法测试卷（第X套）.md`
- `英语基础语法测试卷（第X套）.pdf`
- `英语基础语法测试卷（第X套·答案版）.md`
- `英语基础语法测试卷（第X套·答案版）.pdf`
- `英语基础语法测试卷（第X套·答案总览）.md`
- `英语基础语法测试卷（第X套·答案总览）.pdf`

Also create one combined answer overview PDF for all sets:

- `英语基础语法测试卷答案总览.md`
- `英语基础语法测试卷答案总览.pdf`

The title frontmatter should match the file stem.

## Numbering

Before writing files, compute the next set label from existing files in the current working directory:

```bash
python3 skills/english-worksheet-suite/scripts/next_set_label.py
```

The script should detect both:

- `第一套`
- `第1套`

and return the next label, such as `第三套`.

## Question-writing rules

- Stay tightly within the original knowledge point.
- Do not go beyond basic elementary or junior-middle-school grammar.
- Keep the language simple and exercise-like.
- If the source text is thin, expand it yourself with more basic examples.
- If the source text contains Chinese notes, use them to infer the test point.
- If a knowledge-point heading or source phrasing is awkward, unclear, or note-like, you may rewrite it into a cleaner and more teachable form while preserving the original grammar target.
- Do not output answers, explanations, or answer areas in the question version.
- Keep the number of questions exactly balanced for every knowledge point:
  - 5 multiple-choice
  - 5 either-or

## Required question Markdown structure

The question version must follow this structure:

```markdown
# 英语基础语法测试卷

## 一、单项选择题

每题只有一个正确答案。

### 1. Knowledge Point

1. Question text
   A. ...  B. ...  C. ...  D. ...

## 二、二选一选择题

从括号中选出正确答案。

### 1. Knowledge Point

16. (Do / Are) you speak Chinese?
```

Rules:

- keep global numbering continuous
- do not restart numbering inside a section
- keep all knowledge points in the same order as the source text
- use standard Markdown
- do not wrap the whole result in a code block
- do not add name, class, or score lines unless the user explicitly asks for them
- prefer inline four-option formatting instead of bullet-list options

## Answer-version rules

After generating the question version, generate the answer version.

The answer version should:

- keep the same section order
- keep the same global numbering
- remove the four choices
- fill in the correct answer directly
- use complete correct sentences when that is clearest for comparison
- use explicit answer headings such as `## 一、单项选择题答案` and `## 二、二选一选择题答案`
- if a generated sentence sounds unnatural for basic English teaching, prefer a cleaner textbook-style wording while keeping the same grammar target

The answer overview version should:

- keep only `套号 + 题号 + 答案`
- use `A/B/C/D` for four-option multiple-choice items
- use the original selected word or phrase for either-or items
- render as a dense grid so a whole set can fit on one page
- be derived directly from the verified JSON answer fields, not by heuristic matching

The combined answer overview should:

- include every set in one PDF
- keep one set per page
- use the same dense grid layout on each page

If a source point is flawed or slightly unnatural, preserve the teaching intent and note important ambiguities in the final response.

## Rendering

Compile locally with:

```bash
bash skills/english-worksheet-suite/scripts/render_pdf.sh "英语基础语法测试卷（第X套）.md"
bash skills/english-worksheet-suite/scripts/render_pdf.sh "英语基础语法测试卷（第X套·答案版）.md"
bash skills/english-worksheet-suite/scripts/render_pdf.sh "英语基础语法测试卷（第X套·答案总览）.md"
bash skills/english-worksheet-suite/scripts/render_pdf.sh "英语基础语法测试卷答案总览.md"
```

Current PDF setup:

- local compile only
- `pandoc`
- `xelatex`
- `Songti SC`

## Frontmatter template

Use this YAML block for generated Markdown files:

```yaml
---
title: "英语基础语法测试卷（第X套）"
fontsize: 11pt
geometry: margin=1.8cm
linestretch: 1.22
header-includes:
  - \usepackage{enumitem}
  - \setlength{\parindent}{0pt}
  - \setlength{\parskip}{0.35em}
---
```

For the answer version, change only the title.

For the answer overview version, change only the title and use a compact landscape layout.

For the combined answer overview version, keep all sets in one document and insert page breaks between sets.

## Final response pattern

When finished:

- list the generated files
- state that the PDFs were compiled locally
- mention any source ambiguities that materially affected question writing
- mention that the answer overview is a one-page grid summary
