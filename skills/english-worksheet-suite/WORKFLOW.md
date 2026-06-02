# Worksheet JSON Workflow

## Core rule

同一知识点下的 5 道单项选择题，选项顺序保持固定风格，不刻意把正确答案位置打散。

推荐做法：

- 同一个知识点内，错误干扰项的排列逻辑保持稳定
- 如果题目允许，正确答案在 5 题中的位置可以重复，不需要人为“均匀分布”
- JSON 中的 `options` 顺序就是最终渲染顺序，生成器不会重排

## Data format

源数据文件使用 `worksheet.schema.json` 定义的结构，关键字段如下：

- `title`: 例如 `英语基础语法测试卷（第九套）`
- `set_label`: 例如 `第九套`
- `rendering.option_layout`: 目前固定为 `two_per_line`
- `generation_rules.mcq_option_order`: 固定为 `fixed_within_knowledge_point`
- `knowledge_points[].point_number`: 知识点编号
- `knowledge_points[].title`: 知识点标题文本，不带编号前缀
- `knowledge_points[].mcq[]`: 单选题数组
- `knowledge_points[].either_or[]`: 二选一题数组

## End-to-end

1. 编写或生成 `worksheet.json`
2. 用 `generate_worksheet.py` 生成题卷版和答案版 Markdown
3. 用 `generate_answer_overview.py` 生成单套答案总览版 Markdown
4. 用 `generate_answer_overview_book.py` 生成全部套卷答案总览版 Markdown
5. 用 `render_pdf.sh` 渲染 PDF

示例：

```bash
python3 skills/english-worksheet-suite/scripts/generate_worksheet.py \
  worksheet-data/英语基础语法测试卷（第九套）.json \
  英语基础语法测试卷（第九套）.md \
  英语基础语法测试卷（第九套·答案版）.md

python3 skills/english-worksheet-suite/scripts/generate_answer_overview.py \
  worksheet-data/英语基础语法测试卷（第九套）.json \
  英语基础语法测试卷（第九套·答案总览）.md

python3 skills/english-worksheet-suite/scripts/generate_answer_overview_book.py \
  英语基础语法测试卷答案总览.md

bash skills/english-worksheet-suite/scripts/render_pdf.sh "英语基础语法测试卷（第九套）.md"
bash skills/english-worksheet-suite/scripts/render_pdf.sh "英语基础语法测试卷（第九套·答案版）.md"
bash skills/english-worksheet-suite/scripts/render_pdf.sh "英语基础语法测试卷（第九套·答案总览）.md"
bash skills/english-worksheet-suite/scripts/render_pdf.sh "英语基础语法测试卷答案总览.md"
```
