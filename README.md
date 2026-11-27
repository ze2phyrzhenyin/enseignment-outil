# 多学科教育题卷生成工具

这个仓库现在按“源数据、生成工具、生成物、旁支源码”分区组织。正式题卷数据保留在 `worksheet-data`，脚本和模板保留在 `skills/english-worksheet-suite`，Markdown/PDF 等生成物统一进入 `outputs`，避免继续堆在项目根目录。

## 目录结构

- `worksheet-data/`
  正式题卷 JSON 源数据；英语语法套卷在根目录，数学样例在 `worksheet-data/math`。
- `source-materials/`
  原始资料存档；例如 `source-materials/english/dossier-sans-titre-3` 存放四年级下册期末复习图片来源。
- `skills/english-worksheet-suite/scripts/`
  生成题卷、答案版、答案总览、PDF 和汇总册的脚本。
- `skills/english-worksheet-suite/templates/`
  Pandoc/XeLaTeX 使用的 PDF 样式模板。
- `outputs/worksheets/english/grammar/`
  英语基础语法测试卷的 Markdown/PDF 生成物。
- `outputs/worksheets/english/weekly/`
  三年级下册英语一周四练、综合卷等生成物。
- `outputs/worksheets/english/dossier-sans-titre-3/`
  四年级下册期末语法复习新生成的 8 套题卷、答案版和答案总览。
- `outputs/worksheets/math/`
  数学专项练习的 Markdown/PDF 生成物。
- `outputs/diagrams/uml/`
  UML/LaTeX 图稿、预览图和 PDF 产物。
- `java_source/`
  当前保留的 Java 源码区。

## 核心能力

- 多学科数据源：英语沿用 `knowledge_points`，数学和后续学科使用通用 `sections/items`。
- 一份 JSON 生成三类成品：题卷版、答案版、答案总览，均包含 `Markdown + PDF`。
- 数学画图：几何图优先使用 TikZ，直接进入 XeLaTeX，输出矢量 PDF。
- PDF 后端：默认调用 `pandoc + xelatex`，也可通过环境变量切换到相邻的 `mdtopdf`。
- 模板可扩展：英语使用 `worksheet_style.tex`，数学使用 `math_worksheet_style.tex`。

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

生成英语语法套卷总览：

```bash
bash skills/english-worksheet-suite/scripts/build_catalog.sh
```

生成英语语法答案总览册：

```bash
bash skills/english-worksheet-suite/scripts/build_answer_overview.sh
```

默认输出目录：

- 英语：`outputs/worksheets/english/grammar`
- 数学：`outputs/worksheets/math`

临时切换输出目录：

```bash
WORKSHEET_OUTPUT_DIR=/tmp/worksheet-output \
bash skills/english-worksheet-suite/scripts/build_from_json.sh \
  "worksheet-data/英语基础语法测试卷（第九套）.json"
```

切换到 `mdtopdf` 后端：

```bash
PDF_RENDERER=mdtopdf \
MDTOOL_ROOT=/Users/zephyrsui/Developer/mdtopdf \
bash skills/english-worksheet-suite/scripts/build_from_json.sh \
  "worksheet-data/math/数学几何专项练习（三角形的外角·第一套）.json"
```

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

- `mcq`：单项选择题，使用 `options` 和 `answer_index`。
- `either_or`：二选一题，使用 `choices`。
- `short_answer`：填空或简答题。
- `proof`：证明题，可用 `answer_space_lines` 控制答题空行。

支持的图形：

- `tikz`：推荐方案，适合几何图、坐标图、函数图、标注角度。
- `latex`：直接插入原生 LaTeX。
- `image`：嵌入已有图片，适合照片、扫描图或位图插画。

## 依赖

- `python3`
- `pandoc`
- `xelatex`
- `Ghostscript`
- 系统可用中文字体 `Songti SC`

## 维护原则

- JSON 是正式源数据；`outputs` 下的 Markdown/PDF 是生成物。
- 新学科优先使用 `education.schema.json` 的 `sections/items` 结构。
- 数学图优先写 TikZ；只有真实图片或复杂位图需求才嵌入图片。
- PDF 模板按学科拆分，避免在生成脚本里硬编码版式。
