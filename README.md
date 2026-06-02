# 多学科教育题卷生成工具

这个目录现在整理为一套多学科教育资料生产流程。现有英语语法测试卷继续兼容，同时新增数学学科结构，支持几何图、题卷版、答案版和答案总览 PDF。

## 核心能力

- 多学科数据源：英语沿用 `knowledge_points`，数学和后续学科使用通用 `sections/items`
- 一份 JSON 生成三类成品：题卷版 `Markdown + PDF`、答案版 `Markdown + PDF`、答案总览 `Markdown + PDF`
- 数学画图：几何图优先使用 TikZ，直接进入 XeLaTeX，输出矢量 PDF
- PDF 后端：默认直接调用 `pandoc + xelatex`，也可通过环境变量切换到相邻的 `mdtopdf`
- 模板可扩展：英语使用 `worksheet_style.tex`，数学使用 `math_worksheet_style.tex`

## 目录结构

- [worksheet-data](/Users/zephyrsui/Developer/eng/worksheet-data)
  存放正式源数据；英语在根目录，数学样例在 `worksheet-data/math`
- [skills/english-worksheet-suite/scripts](/Users/zephyrsui/Developer/eng/skills/english-worksheet-suite/scripts)
  生成 Markdown、答案总览和 PDF 的脚本
- [skills/english-worksheet-suite/templates](/Users/zephyrsui/Developer/eng/skills/english-worksheet-suite/templates)
  PDF LaTeX 样式模板
- [skills/english-worksheet-suite/worksheet.schema.json](/Users/zephyrsui/Developer/eng/skills/english-worksheet-suite/worksheet.schema.json)
  旧英语套卷 schema
- [skills/english-worksheet-suite/education.schema.json](/Users/zephyrsui/Developer/eng/skills/english-worksheet-suite/education.schema.json)
  新多学科 schema

## 数学数据格式

数学采用 `schema_version: "1.1"`，核心结构如下：

```json
{
  "subject": { "code": "math", "name": "数学" },
  "title": "数学几何专项练习（三角形的外角·第一套）",
  "worksheet_name": "数学几何专项练习",
  "rendering": { "template": "math_worksheet_style" },
  "sections": [
    {
      "title": "基础过关",
      "items": [
        {
          "type": "mcq",
          "question": "如图，...",
          "options": ["110°", "100°", "95°", "85°"],
          "answer_index": 1,
          "answer_text": "100°",
          "answer_sentence": "计算过程...",
          "figure": {
            "type": "tikz",
            "caption": "第1题图",
            "source": "\\begin{tikzpicture}...\\end{tikzpicture}"
          }
        }
      ]
    }
  ]
}
```

支持的题型：

- `mcq`：单项选择题，使用 `options` 和 `answer_index`
- `either_or`：二选一题，使用 `choices`
- `short_answer`：填空或简答题
- `proof`：证明题，可用 `answer_space_lines` 控制答题空行

支持的图形：

- `tikz`：推荐方案，适合几何图、坐标图、函数图、标注角度
- `latex`：直接插入原生 LaTeX
- `image`：嵌入已有图片，适合照片、扫描图或 AI 生成位图

## 常用命令

生成数学样例：

```bash
cd /Users/zephyrsui/Developer/eng
bash skills/english-worksheet-suite/scripts/build_from_json.sh \
  "worksheet-data/math/数学几何专项练习（三角形的外角·第一套）.json"
```

生成英语旧套卷：

```bash
cd /Users/zephyrsui/Developer/eng
bash skills/english-worksheet-suite/scripts/build_from_json.sh \
  "worksheet-data/英语基础语法测试卷（第九套）.json"
```

使用默认 PDF 后端：

```bash
bash skills/english-worksheet-suite/scripts/render_pdf.sh "数学几何专项练习（三角形的外角·第一套）.md"
```

切换到 `mdtopdf` 后端：

```bash
PDF_RENDERER=mdtopdf \
MDTOOL_ROOT=/Users/zephyrsui/Developer/mdtopdf \
bash skills/english-worksheet-suite/scripts/build_from_json.sh \
  "worksheet-data/math/数学几何专项练习（三角形的外角·第一套）.json"
```

`render_pdf.sh` 会把当前题卷模板通过 `--include-in-header` 传给 `mdtopdf`，因此不需要复制模板；如果以后要把模板沉到 `mdtopdf`，可把 `math_worksheet_style.tex` 的内容迁移到 `mdtopdf/tex/*-header.tex` 并配置对应 profile。

## 画图方案

数学几何图的默认方案是 TikZ。

选择 TikZ 的原因：

- 输出是矢量图，PDF 放大和打印都清晰
- 点、线、角、虚线、辅助线、角度标注都可以参数化
- 和 XeLaTeX/Pandoc 管线天然兼容，不需要额外截图或图片转换
- 同一题图可以作为 JSON 字段长期维护，便于后续批量生成和微调

后续如果要做函数图或统计图，可以继续在 TikZ 内扩展；如果要做真实图片、插画或扫描题图，再使用 `figure.type: "image"`。

## 依赖

- `python3`
- `pandoc`
- `xelatex`
- `Ghostscript`
- 系统可用中文字体 `Songti SC`

当前验证通过的输出：

- `数学几何专项练习（三角形的外角·第一套）.pdf`
- `数学几何专项练习（三角形的外角·第一套·答案版）.pdf`
- `数学几何专项练习（三角形的外角·第一套·答案总览）.pdf`

## 维护原则

- JSON 是正式源数据，根目录 Markdown/PDF 是生成物
- 新学科优先使用 `education.schema.json` 的 `sections/items` 结构
- 数学图优先写 TikZ；只有真实图片或复杂位图需求才嵌入图片
- PDF 模板按学科拆分，避免在生成脚本里硬编码版式
