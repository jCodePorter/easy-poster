# easy-poster 开发计划（0.2.2 → 0.5.0）

> 状态：已确认
> 确认日期：2026-12-13
> 技术选型：Jackson 2.17.x（模板 JSON）、Apache PDFBox 2.0.x（PDF 输出）、metadata-extractor 2.19.x（EXIF 方向）
> 兼容约束：Java 8、UTF-8、现有 API 默认行为不变
> 范围边界：仅库形态演进，不含在线编辑器、渲染服务、动画
> 详细迭代计划：[0.3.0 开发计划](./0.3.0-development-plan.md)、[0.4.0 开发计划](./0.4.0-development-plan.md)、[0.4.1 开发计划](./0.4.1-development-plan.md)、[0.4.2 开发计划](./0.4.2-development-plan.md)

## 1. 版本节奏

| 版本 | 主题 | 核心目标 | 粗估人日 |
|---|---|---|---|
| 0.2.2 | 工程整备 | 版本/文档对齐、测试基线 | 2–3 |
| 0.3.0 | 模板化 + 输出管线 | JSON 模板、数据绑定、背景控制、PNG/JPG/PDF | 8–12 |
| 0.4.0 | 布局与元素管理 | 容器（Flex/Grid）、z-order、增删改 | 8–10 |
| 0.4.1 | 文本增强 | 垂直对齐、多行 autoFit、阴影/描边、字体加载 | 4–6 |
| 0.4.2 | 图片增强 | fit 模式、滤镜、EXIF、远程缓存 | 4–6 |
| 0.5.0 | 生态扩展 | 条码、图表主题与新类型、表格等新元素、批量 | 10–15 |
| 0.6.0（可选） | 打印与矢量 | 矢量 PDF、CMYK、出血/裁切线、SVG | 10–15 |

依赖关系：0.2.2 → 0.3.0（PosterOptions/元素注册表是后续地基）→ 0.4.0 → 0.4.1/0.4.2 → 0.5.0。

## 2. 0.2.2 工程整备（前置）

| 任务 | 内容 | 验收 |
|---|---|---|
| 版本对齐 | `pom.xml` 为 `0.1.1`，分支/README 已是 0.2.1，统一到 0.2.2 | `mvn test` 通过，版本号一致 |
| 文档同步 | README 的“未来规划”清理已完成项（下划线/换行/渐变/行高/字间距），补齐 0.2.1 更新记录 | README 与代码一致 |
| 测试基线 | 为几何/布局（Dimension、Position、RotateUtils、TextSplitter）补单元测试；新增 `ImageAssert` 金图对比（容差），先覆盖 3–5 个核心 UI 用例 | 不依赖人工看图的回归用例落地 |
| 构建约束 | 确认 Java 8、UTF-8；不引入无关重构 | 本地 `mvn test` 全绿 |

## 3. 0.3.0 模板化与输出管线

目标：以 JSON 模板 + 数据 Map 生成图片，支持背景控制与 PDF 输出，并保持现有链式 API 完全兼容。

关键交付物：

- `options`：`PosterOptions`、`Background`、`Fit`
- `output`：`OutputFormat`、`PosterEncoder`、`ImagePosterEncoder`、`PdfPosterEncoder`
- `template`：`PosterTemplate`、`ElementNode`、`TemplateParser`、`TemplateRenderer`、`JsonBinder`、`ElementRegistry`、`ElementCodec`、`PosterSerializer`
- 文档：`docs/template-schema.md`、`upgrade/v0.3.0.md`

验收摘要：模板 + 数据可稳定出图；基础元素可序列化并往返一致；非法模板报错含元素路径；默认白底行为不变；老 API 无需修改。

详细任务、接口与 JSON 规范见 [0.3.0 开发计划](./0.3.0-development-plan.md)。

## 4. 0.4.0 布局容器与元素管理

| 任务 | 内容 | 验收 |
|---|---|---|
| ContainerElement | padding/背景/边框/圆角/裁剪/zIndex 的通用容器 | 子元素可被容器裁剪 |
| FlexContainer | row/column、gap、justify、align、wrap | 嵌套两层布局正确 |
| GridContainer | rows/cols 或 cellSize、gap | 单元格对齐正确 |
| 测量模型 | 引入 `LayoutConstraints`/`LayoutContext`，容器以内容区为原点统一偏移，不修改子元素 position | 布局单测不依赖像素 |
| 元素管理 | id、zIndex、get/find/remove/update/replace/clear，稳定排序 | zIndex 可覆盖添加顺序；删改不影响其他元素 |
| ComposeElement | 保留现有行为，内部可选复用新布局 | 老用例输出不变 |

## 5. 0.4.1 文本增强

| 任务 | 内容 | 验收 |
|---|---|---|
| 垂直对齐 | 横排多行整体 TOP/CENTER/BOTTOM（配合显式宽高 API） | 固定框内垂直居中/置底 |
| 多行 autoFit | 按宽 × 高迭代字体大小 | 3 行文本自动缩放且不溢出 |
| 高度溢出 | 最大高度 + ELLIPSIS/CLIP | 超出部分按策略处理 |
| 阴影/描边 | 离屏图层合成，评估性能 | 样张正确、耗时基线记录 |
| 字体加载 | `fontDir` 扫描 ttf/otf、注册与回退链 | 服务端无系统字体时仍可渲染 |
| 断行优化（可选） | 将测试中的 Knuth-Plass 拆分器产品化 | 断行结果单测覆盖 |

## 6. 0.4.2 图片增强

| 任务 | 内容 | 验收 |
|---|---|---|
| fit 模式 | cover/contain/fill，避免固定拉伸变形 | 不同宽高比不变形 |
| 圆角与滤镜 | 四角独立圆角、模糊/灰度/明暗/对比度 | 滤镜样张 |
| EXIF 方向 | 自动纠正手机照片方向 | EXIF 样图方向正确 |
| 远程缓存 | URL → BufferedImage 缓存，保留 SSRF 校验 | 重复渲染同一 URL 只请求一次 |

## 7. 0.5.0 生态扩展

| 方向 | 内容 |
|---|---|
| 二维码/条码 | 暴露纠错级别、边距、颜色、Logo；支持 Code128/EAN13 等条码 |
| 图表 | 抽 `ChartTheme` 统一主题；新增面积图、散点、横向柱（优先），雷达/仪表盘/组合图后续；数值格式化 |
| 新元素 | 表格、进度条、评分、徽章/丝带、印章、头像组（按使用频率排序） |
| 性能/批量 | 资源预取与并行下载、布局缓存、`PosterBatch` 批量出图、多页 |

## 8. 0.6.0（可选）打印与矢量

- 矢量 PDF（形状与文本走内容流，阴影等特效用位图）；
- CMYK、出血线、裁切标记；
- SVG 输出（Batik/JFreeSVG）；
- 打印物理尺寸与 DPI 校准。

## 9. 横切规范

| 类别 | 约定 |
|---|---|
| 完成定义 | 新功能必须同时提供功能测试 + UI 输出测试；新增类含 `@author`/`@since` 与 Javadoc；UTF-8 |
| 发布物 | `upgrade/vX.Y.Z.md`、README 更新、`output/` 样张 |
| 兼容性 | Java 8；默认行为不改变；破坏性变更单独写入升级说明 |
| 提交 | 由项目维护者执行提交，助手不自动 commit |
| 依赖 | Jackson、PDFBox、metadata-extractor；不引入表达式引擎 |

## 10. 风险与对策

| 风险 | 对策 |
|---|---|
| 容器测量重构影响现有元素 | 先落测量模型并补单测，ComposeElement 保持行为不变 |
| 金图对比跨环境不稳定 | 测试固定字体、像素差容限，UI 用例标记环境相关 |
| PDF 中文/字体嵌入 | 首版位图嵌入规避；矢量版统一字体加载与子集嵌入 |
| 模板 schema 演进 | `version` 字段 + 迁移说明，向后兼容优先 |
| 特效性能 | 阴影/描边走离屏图层，先测基线再优化 |
| 依赖体积增加 | PDFBox/Jackson 后续可改为 optional，按需引入 |

## 11. 变更记录

| 日期 | 内容 |
|---|---|
| 2026-12-13 | 创建计划；确认技术选型（Jackson + PDFBox 2.0.x）；创建 `0.3.0` 分支 |
| 2026-12-16 | 创建 0.4.0 开发计划；从 `0.3.0` 创建并切换 `0.4.0` 分支 |
| 2026-12-16 | 完成 0.4.0 布局与元素管理开发：测量模型、Container/Flex/Grid、元素管理、模板扩展、样张与文档 |
| 2026-12-16 | 创建 0.4.1 文本增强开发计划；从 `0.4.0` 创建并切换 `0.4.1` 分支 |
| 2026-12-17 | 创建 0.4.2 图片增强开发计划；从 `0.4.1` 创建并切换 `0.4.2` 分支 |
| 2026-12-17 | 完成 0.4.2 图片增强开发：fit 模式、四角圆角、滤镜、EXIF 方向纠正、远程 SSRF/缓存、统一加载链路、模板扩展、样张与文档 |
