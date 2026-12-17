# easy-poster 模板字段参考

本文档描述 easy-poster 0.4.1 的模板 JSON 结构（`version = 1`），包括背景、通用元素字段、定位、颜色、各元素类型以及嵌套元素。

## 目录

- [1. 快速开始](#1-快速开始)
- [2. 顶层结构](#2-顶层结构)
- [3. 数据绑定](#3-数据绑定)
- [4. 通用元素字段](#4-通用元素字段)
- [5. 定位与边距](#5-定位与边距)
- [6. 颜色、渐变与阴影](#6-颜色渐变与阴影)
- [7. 背景](#7-背景)
- [8. 元素字段](#8-元素字段)
- [9. 嵌套元素](#9-嵌套元素)
- [10. 校验与错误](#10-校验与错误)
- [11. 模板导出](#11-模板导出)
- [12. 完整示例](#12-完整示例)

## 1. 快速开始

```java
String json = "{\"version\":1,\"width\":750,\"height\":1334,"
        + "\"background\":{\"type\":\"solid\",\"color\":\"#FFFFFF\"},"
        + "\"elements\":[{\"type\":\"text\",\"text\":\"欢迎 ${name}\",\"fontSize\":48,"
        + "\"position\":{\"mode\":\"relative\",\"anchor\":\"TOP_CENTER\","
        + "\"margin\":{\"top\":80}}}]}";

Map<String, Object> data = new HashMap<>();
data.put("name", "easy-poster");

PosterTemplate template = new TemplateParser().parse(json);
EasyPoster poster = TemplateRenderer.toPoster(template, data);

poster.asFile("png", "output/welcome.png");
byte[] pdf = poster.asBytes("pdf");
String exported = PosterSerializer.toJson(poster);
```

相关入口：

| 类 | 用途 |
|---|---|
| `TemplateParser` | 解析 JSON 字符串、`InputStream` 或 Jackson `JsonNode`，返回 `PosterTemplate` |
| `TemplateRenderer` | 绑定数据并渲染为 `EasyPoster` 或 `BufferedImage` |
| `PosterSerializer` | 将 `EasyPoster` / 元素列表导出为模板 JSON |
| `TemplateRenderOptions` | 严格字段校验、缺失值策略 |
| `TemplateException` | 模板错误，`getPath()` 返回出错字段路径 |

## 2. 顶层结构

```json
{
  "version": 1,
  "width": 750,
  "height": 1334,
  "background": { "type": "solid", "color": "#FFFFFF" },
  "elements": []
}
```

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `version` | int | 否 | 模板版本，缺省为 `1`，当前仅支持 `1` |
| `width` | int | 是 | 画布宽度，必须大于 0 |
| `height` | int | 是 | 画布高度，必须大于 0 |
| `background` | object | 否 | 画布背景，缺省为白底 |
| `elements` | array | 否 | 元素列表，按数组顺序绘制 |

## 3. 数据绑定

渲染前，`JsonBinder` 会递归处理模板中所有字符串值：

| 写法 | 说明 |
|---|---|
| `"${key}"` | 整串占位；数据值为数字/布尔时保留 JSON 类型 |
| `"${user.name}"` | 点号逐层访问嵌套 `Map` |
| `"欢迎 ${name}"` | 局部占位，按字符串拼接 |
| `"$${name}"` | 转义，输出字面量 `${name}` |

`TemplateRenderOptions`：

```java
TemplateRenderOptions options = TemplateRenderOptions.builder()
        .strictKeys(true)                                  // 默认 true，未知字段报错
        .missingValuePolicy(MissingValuePolicy.STRICT)     // 默认 STRICT，缺失键报错
        .build();

EasyPoster poster = TemplateRenderer.toPoster(template, data, options);
```

`MissingValuePolicy` 取值：

| 值 | 说明 |
|---|---|
| `STRICT` | 缺失键抛出 `TemplateException` |
| `EMPTY` | 缺失键替换为空串 |

## 4. 通用元素字段

所有元素都支持以下字段（`repeat` 除外，见 9.2）：

| 字段 | 类型 | 说明 |
|---|---|---|
| `type` | string | 元素类型，必填 |
| `id` | string | 可选标识，可用于元素查找、更新与替换 |
| `zIndex` | int | 绘制层级，默认 0；越大越靠上，同值保持出现/添加顺序 |
| `position` | string/object | 定位，见第 5 节 |
| `alpha` | number | 透明度，0–1，默认 1 |
| `rotate` | int | 旋转角度（度），默认 0 |
| `color` | string | 主色；文本中同时作为块级文字颜色 |
| `gradient` | object | 渐变填充，见 6.2 |
| `shadow` | object | 阴影，见 6.3 |

注意事项：

- 严格模式下，元素出现未在本文档列出的字段会报错；可通过 `strictKeys(false)` 关闭；
- `line` 使用画布绝对坐标绘制，忽略 `position`；
- `qrcode` 当前忽略 `rotate` 与 `shadow`；
- `zIndex` 不改变元素列表顺序，仅影响渲染绘制顺序。

## 5. 定位与边距

`position` 支持三种写法。

字符串（等价于相对定位，边距为 0）：

```json
"position": "CENTER"
```

绝对定位：

```json
"position": { "mode": "absolute", "x": 40, "y": 300, "anchor": "TOP_LEFT" }
```

相对定位：

```json
"position": { "mode": "relative", "anchor": "BOTTOM_CENTER", "margin": { "bottom": 60 } }
```

规则：

- `anchor` 取值（忽略大小写与下划线）：`CENTER`、`LEFT_CENTER`、`RIGHT_CENTER`、`TOP_LEFT`、`TOP_CENTER`、`TOP_RIGHT`、`LEFT_BOTTOM`、`BOTTOM_CENTER`、`RIGHT_BOTTOM`；
- `absolute` 模式 `x` / `y` 必填，`anchor` 默认 `TOP_LEFT`；
- `relative` 模式 `anchor` 必填，`margin` 可省略（默认 0）；
- 未配置 `position` 时从坐标原点开始绘制。

`margin` 支持三种写法：

```json
"margin": 20
```

```json
"margin": { "left": 10, "top": 20, "right": 10, "bottom": 20 }
```

```json
"margin": [10, 20, 10, 20]
```

数组顺序为 `[left, top, right, bottom]`。

## 6. 颜色、渐变与阴影

### 6.1 颜色

支持两种格式，由 `ColorParser` 解析：

| 格式 | 说明 |
|---|---|
| `#RRGGBB` | 不透明颜色 |
| `#AARRGGBB` | 带透明度颜色，alpha 在前 |

### 6.2 渐变

```json
"gradient": {
  "colors": ["#FF6B6B", "#4ECDC4"],
  "direction": "LEFT_RIGHT",
  "type": "LINEAR",
  "fractions": [0, 1]
}
```

| 字段 | 必填 | 说明 |
|---|---|---|
| `colors` | 是 | 至少 2 个颜色 |
| `direction` | 是 | `TOP_BOTTOM`、`LEFT_RIGHT`、`TOP_LEFT_RIGHT_BOTTOM`、`TOP_RIGHT_LEFT_BOTTOM` |
| `type` | 否 | `LINEAR`（默认）、`RADIAL` |
| `fractions` | 否 | 颜色位置，长度必须与 `colors` 一致 |

### 6.3 阴影

```json
"shadow": { "color": "#66000000", "offsetX": 4, "offsetY": 4, "blurRadius": 8 }
```

| 字段 | 必填 | 默认 | 说明 |
|---|---|---|---|
| `color` | 是 | - | 阴影颜色 |
| `offsetX` | 否 | 0 | 水平偏移 |
| `offsetY` | 否 | 0 | 垂直偏移 |
| `blurRadius` | 否 | 0 | 模糊半径 |

## 7. 背景

| type | 字段 | 示例 |
|---|---|---|
| `solid` | `color` | `{ "type": "solid", "color": "#FFFFFF" }` |
| `transparent` | 无 | `{ "type": "transparent" }` |
| `image` | `src`、`fit` | `{ "type": "image", "src": "classpath:bg.jpg", "fit": "COVER" }` |
| `gradient` | `colors`、`direction`、`gradientType`、`fractions` | `{ "type": "gradient", "colors": ["#FF6B6B", "#4ECDC4"], "direction": "LEFT_RIGHT" }` |

`fit` 取值：`COVER`（铺满裁剪）、`CONTAIN`（完整显示）、`TILE`（平铺）、`FILL`（拉伸），缺省 `COVER`。

注意：背景渐变使用 `gradientType`，元素渐变使用 `type`。

## 8. 元素字段

### 8.1 text

`text` 与 `spans` 二选一，必须提供其中一个。

| 字段 | 说明 |
|---|---|
| `text` | 纯文本快捷写法 |
| `spans` | 富文本片段数组，不能为空 |
| `spans[].text` | 片段文本，必填 |
| `spans[].fontName` / `fontStyle` / `fontSize` | 片段字体 |
| `spans[].color` | 片段颜色 |
| `spans[].underline` / `strikeThrough` / `letterSpacing` | 片段修饰 |
| `spans[].backgroundColor` | 片段背景色 |
| `spans[].backgroundPadding` / `backgroundRadius` | 片段背景内边距与圆角 |
| `fontName` / `fontStyle` / `fontSize` | 块级字体 |
| `textAlign` | `LEFT`、`CENTER`、`RIGHT`、`JUSTIFY` |
| `baseLine` | `BASE_LINE`、`TOP`、`BOTTOM`、`CENTER` |
| `maxTextWidth` | 自动换行宽度 |
| `lineHeight` | 行高 |
| `maxLines` | 最大行数 |
| `textOverflow` | `CLIP`、`ELLIPSIS` |
| `letterSpacing` / `underline` / `strikeThrough` | 块级修饰 |
| `writingMode` | `HORIZONTAL`、`VERTICAL` |
| `columnDirection` | `RIGHT_TO_LEFT`、`LEFT_TO_RIGHT` |
| `maxVerticalWidth` | 竖排单列最大高度 |
| `verticalAlign` | `TOP`、`CENTER`、`BOTTOM`；竖排时表示列内对齐，横排且存在 `height`（或 `autoFit.targetHeight`）时表示文本框整体垂直对齐 |
| `columnSpacing` | 竖排列间距 |
| `width` | 正整数，可选；横排文本框宽度，启用换行并作为对齐与测量框；与 `maxTextWidth` 共存时换行宽取较小值 |
| `height` | 正整数，可选；横排文本框高度，启用高度限行与垂直对齐，测量高度固定为该值 |
| `stroke` | 文本描边对象 `{ "color": "#FFFFFF", "width": 3 }`，`color` 与 `width` 均必填，`width` 必须大于 0 |
| `lineBreakStrategy` | `GREEDY`（默认贪心断行）、`KNUTH_PLASS`（全局最优断行，均衡行宽并规避行首行尾禁则） |
| `autoFit` | `{ "targetWidth": 600, "minFontSize": 12, "targetHeight": 240 }`；`targetWidth`、`minFontSize` 必填，`targetHeight` 可选且必须为正整数；省略 `targetHeight` 时为旧版单行宽度自适应，提供时启用宽×高多行自适应 |
| `shadow` | 公共字段；文本节点的 `shadow` 作用于字形轮廓（包含描边外形） |
| `fontName` | 可引用已加载字体家族名、系统字体名或宿主配置的回退字体名称；`fontDir` 仅支持宿主代码配置，模板不提供该字段 |

组合限制：

- `width`、`height` 与 `autoFit.targetHeight` 仅支持横排（`writingMode = HORIZONTAL`）；竖排模板出现这些字段时解析阶段抛出 `TemplateException`，路径指向对应字段；
- 竖排文本继续使用现有 `verticalAlign`、`maxVerticalWidth`、`columnSpacing` 能力；
- 未设置 `width`/`height`/`stroke` 与新版 `autoFit` 时，模板渲染结果与旧版本一致；
- 未设置 `lineBreakStrategy` 或设置为 `GREEDY` 时沿用原有贪心断行，输出与旧版本一致。

增强文本示例：

```json
{
  "type": "text",
  "text": "限时特惠",
  "fontName": "Dialog",
  "fontSize": 52,
  "color": "#1F2D3D",
  "width": 420,
  "height": 180,
  "textAlign": "CENTER",
  "verticalAlign": "CENTER",
  "lineHeight": 64,
  "textOverflow": "ELLIPSIS",
  "shadow": { "color": "#66000000", "offsetX": 4, "offsetY": 6, "blurRadius": 8 },
  "stroke": { "color": "#FFFFFF", "width": 3 },
  "autoFit": { "targetWidth": 420, "targetHeight": 180, "minFontSize": 16 }
}
```

### 8.2 image

| 字段 | 说明 |
|---|---|
| `src` | 必填，支持 `http(s)://`、`classpath:` 与本地文件路径 |
| `width` / `height` | 目标尺寸，必须同时提供或同时省略；省略时使用原图尺寸 |
| `fit` | 可选，图片适配方式：`COVER`（铺满裁剪）、`CONTAIN`（完整显示，不足区域透明）、`TILE`（按源图尺寸平铺）、`FILL`（拉伸），默认 `FILL`（与旧版拉伸一致） |
| `crop` | 裁剪比例，如 `"1:1"`、`"4:3"` |
| `roundCorner` | 预渲染圆角半径（与 `cornerRadius` 互斥） |
| `cornerRadius` | 渲染期四角圆角：数字（四角相同）或 `{ "topLeft": 24, "topRight": 24, "bottomRight": 0, "bottomLeft": 0 }`，各角非负整数；与 `clip`、`roundCorner` 互斥 |
| `filter` | 图片滤镜对象，允许键：`blurRadius`（整数，0–50）、`grayscale`（布尔）、`brightness`（数字，-1–1）、`contrast`（数字，-1–1），各项可省略，默认分别为 0、false、0、0；处理顺序为灰度 → 明暗 → 对比度 → 模糊 |
| `clip` | `{ "shape": "CIRCLE" }` 或 `{ "shape": "ROUNDED_RECT", "radius": 20 }`，与 `cornerRadius` 互斥 |
| `border` | `{ "size": 4, "color": "#FFFFFF" }` |
| `overlayGradient` | 蒙层渐变，结构同 `gradient` |

示例：

```json
{
  "type": "image",
  "src": "https://example.com/photo.jpg",
  "width": 360,
  "height": 240,
  "fit": "COVER",
  "cornerRadius": { "topLeft": 24, "topRight": 24, "bottomRight": 0, "bottomLeft": 0 },
  "filter": { "blurRadius": 2, "grayscale": false, "brightness": 0.08, "contrast": 0.15 },
  "border": { "size": 4, "color": "#FFFFFF" }
}
```

说明：

- `cornerRadius` 与 `clip`/`roundCorner` 同时出现时报错，路径指向 `elements[i].cornerRadius`；
- `fit` 非法值报 `elements[i].fit`；`cornerRadius` 结构错误报对应角路径（如 `elements[i].cornerRadius.topLeft`），负值报 `elements[i].cornerRadius`；
- `filter` 必须为对象；严格模式下未知键报 `elements[i].filter.xxx`；类型错误与越界报对应字段路径（如 `elements[i].filter.brightness`、`elements[i].filter.blurRadius`）；
- 通过 URL、文件或 classpath 加载的图片会自动按 EXIF Orientation 纠正方向；远程 URL 在进程级缓存 TTL 内复用已纠正图片。

### 8.3 rectangle

| 字段 | 说明 |
|---|---|
| `width` / `height` | 必填，大于 0 |
| `arc` | 统一圆角（等价于 `arcWidth = arcHeight = arc`） |
| `arcWidth` / `arcHeight` | 椭圆圆角宽高 |
| `cornerRadius` | 数字（四角相同）或 `{ "topLeft": 0, "topRight": 30, "bottomRight": 0, "bottomLeft": 30 }` |
| `border` | `{ "size": 4, "color": "#FF0000", "style": "DASH" }`，`style` 为 `LineStyle` |

### 8.4 circle

| 字段 | 说明 |
|---|---|
| `radius` | 半径；与 `width`/`height` 互斥 |
| `width` / `height` | 椭圆宽高，必须同时提供 |
| `border` | 同 rectangle |

### 8.5 line

| 字段 | 说明 |
|---|---|
| `start` / `end` | `{ "x": 10, "y": 10 }`，画布绝对坐标 |
| `points` | 折线点数组（至少 2 个），与 `start`/`end` 互斥 |
| `borderSize` | 线宽，默认 1 |
| `lineStyle` | `DASH`、`DOT`、`DASH_DOT` |
| `lineCap` | `BUTT`、`ROUND`、`SQUARE` |
| `arrow` | `{ "direction": "END", "size": 10 }`，`direction` 为 `START`、`END`、`BOTH` |
| `dashPattern` | 自定义虚线数组，如 `[10, 5]` |

### 8.6 qrcode

| 字段 | 说明 |
|---|---|
| `content` | 必填，二维码内容 |
| `width` / `height` | 必填，大于 0 |

### 8.7 fivePointedStar

| 字段 | 说明 |
|---|---|
| `radius` | 必填，大于 0 |
| `borderSize` | 边框宽度 |

### 8.8 regularPolygon

| 字段 | 说明 |
|---|---|
| `radius` | 必填，大于 0 |
| `edges` | 边数，必填，至少 3 |

### 8.9 barChart

| 字段 | 说明 |
|---|---|
| `width` / `height` | 必填 |
| `categories` | 分类字符串数组，必填 |
| `series` | 必填，`[{ "name": "...", "values": [12, 20], "color": "#4ECDC4" }]` |
| `title` / `showTitle` | 标题与开关 |
| `showLegend` / `showGrid` / `showAxis` / `showValueLabel` | 显示开关 |
| `stacked` / `percentStacked` / `showStackTotalLabel` | 堆叠模式与合计标签 |
| `valueRange` | `{ "min": 0, "max": 100 }` |
| `padding` | `{ "top": 24, "right": 24, "bottom": 24, "left": 24 }` |
| `backgroundColor` / `axisColor` / `gridColor` / `labelColor` / `valueLabelColor` | 颜色 |
| `titleFontSize` / `labelFontSize` / `legendFontSize` / `valueLabelFontSize` | 字号 |
| `yAxisTickCount` / `axisStrokeWidth` | 坐标轴 |
| `maxBarWidth` / `minBarWidth` / `barArc` | 柱体 |
| `categoryGapRatio` / `barGapRatio` | 间距比例 |
| `legendItemGap` / `legendMarkerSize` | 图例 |

### 8.10 lineChart

| 字段 | 说明 |
|---|---|
| `width` / `height` | 必填 |
| `categories` / `series` | 同 barChart |
| `title` / `showTitle` / `showLegend` / `showGrid` / `showAxis` / `showValueLabel` | 标题与开关 |
| `valueRange` / `padding` / 颜色 / 字号 | 同 barChart |
| `yAxisTickCount` / `axisStrokeWidth` | 坐标轴 |
| `lineStrokeWidth` / `markerRadius` | 折线与数据点 |
| `smoothAlgorithm` | `BEZIER`、`MONOTONE` |
| `smoothTension` | 平滑张力 |

### 8.11 pieChart

| 字段 | 说明 |
|---|---|
| `width` / `height` | 必填 |
| `slices` | 必填，`[{ "name": "...", "value": 30, "color": "#FF6B6B" }]` |
| `mode` | `PIE`、`DONUT`、`ROSE` |
| `legendDisplayMode` / `labelDisplayMode` | `NAME`、`VALUE`、`PERCENT`、`NAME_VALUE`、`NAME_PERCENT` |
| `showLegend` / `showLabel` / `showTitle` / `title` | 显示开关与标题 |
| `startAngle` | 起始角 |
| `donutInnerRadiusRatio` / `roseInnerRadiusRatio` | 环形/玫瑰图内半径比例 |
| `minLabelAngle` / `minLabelBand` | 标签避让 |
| `palette` | 调色板颜色数组 |
| `padding` / `backgroundColor` / `labelColor` | 样式 |
| `titleFontSize` / `legendFontSize` / `labelFontSize` / `legendItemGap` / `legendMarkerSize` | 字号与图例 |

### 8.12 funnelChart

| 字段 | 说明 |
|---|---|
| `width` / `height` | 必填 |
| `data` | 必填，`[{ "name": "...", "value": 100, "color": "#4ECDC4" }]` |
| `legendDisplayMode` / `labelDisplayMode` | 同 pieChart |
| `showLegend` / `showLabel` / `showTitle` / `title` | 显示开关与标题 |
| `palette` / `padding` / `backgroundColor` / `labelColor` | 样式 |
| `titleFontSize` / `legendFontSize` / `labelFontSize` / `legendItemGap` / `legendMarkerSize` | 字号与图例 |

### 8.13 container

通用容器，支持内边距、背景、边框、圆角、裁剪与子元素局部布局。子元素以内容区左上角为局部坐标原点。

| 字段 | 说明 |
|---|---|
| `width` / `height` | 必填，大于 0 |
| `padding` | 数字、对象 `{left,top,right,bottom}` 或数组 `[left,top,right,bottom]`，默认 0；四边非负且内容区宽高必须大于 0 |
| `color` / `gradient` | 背景填充（公共字段） |
| `border` | `{ "size": 2, "color": "#E5E7EB", "style": "DASH" }`，`style` 取 `LineStyle`（`DASH`、`DOT`、`DASH_DOT`），省略时绘制实线边框 |
| `cornerRadius` | 数字（四角相同）或 `{ "topLeft": 0, "topRight": 30, "bottomRight": 0, "bottomLeft": 30 }` |
| `clip` | boolean，默认 `false`，开启后裁剪超出容器形状的子元素内容 |
| `children` | 子元素节点数组，递归嵌套，错误路径如 `elements[0].children[1].padding` |

```json
{
  "type": "container",
  "width": 300,
  "height": 160,
  "padding": 16,
  "color": "#F5F7FA",
  "border": { "size": 2, "color": "#E5E7EB" },
  "cornerRadius": 12,
  "clip": true,
  "children": [
    { "type": "rectangle", "width": 120, "height": 60, "color": "#4E7DF0" }
  ]
}
```

### 8.14 flex

包含 container 全部字段，并按主轴/交叉轴排列流内子元素。

| 字段 | 取值 | 默认 |
|---|---|---|
| `direction` | `ROW` / `COLUMN` | `ROW` |
| `gap` | int，≥ 0 | 0 |
| `justify` | `START` / `CENTER` / `END` / `SPACE_BETWEEN` / `SPACE_AROUND` / `SPACE_EVENLY` | `START` |
| `align` | `START` / `CENTER` / `END` | `START` |
| `wrap` | boolean | `false` |

```json
{
  "type": "flex",
  "width": 480,
  "height": 200,
  "padding": 12,
  "gap": 10,
  "direction": "ROW",
  "justify": "SPACE_BETWEEN",
  "align": "CENTER",
  "wrap": true,
  "children": [
    { "type": "rectangle", "width": 100, "height": 60, "color": "#FF6B6B" },
    { "type": "rectangle", "width": 100, "height": 60, "color": "#4ECDC4" }
  ]
}
```

### 8.15 grid

包含 container 全部字段，并按网格排列流内子元素。

| 字段 | 说明 |
|---|---|
| `columns` / `rows` | 正整数，行列模式；与 `cellWidth`/`cellHeight` 互斥，至少提供一项；列数不足时自动推导行数，行数不足时自动推导列数 |
| `cellWidth` / `cellHeight` | 正整数的固定单元格模式，必须成对出现；单元格按容器内容区尺寸与 `gap` 铺排 |
| `gap` | int，≥ 0，行列间距，默认 0 |
| `horizontalAlign` / `verticalAlign` | 单元格内对齐：`START` / `CENTER` / `END`，默认 `START` |

```json
{
  "type": "grid",
  "width": 360,
  "height": 180,
  "columns": 3,
  "gap": 12,
  "horizontalAlign": "CENTER",
  "verticalAlign": "CENTER",
  "children": [
    { "type": "rectangle", "width": 60, "height": 40, "color": "#FF6B6B" },
    { "type": "rectangle", "width": 60, "height": 40, "color": "#4ECDC4" },
    { "type": "rectangle", "width": 60, "height": 40, "color": "#FFC542" }
  ]
}
```

## 9. 嵌套元素

### 9.1 compose

以一个元素为基准，在其相对方向追加子元素。

```json
{
  "type": "compose",
  "base": { "type": "image", "src": "classpath:logo.png", "width": 80, "height": 80 },
  "children": [
    {
      "direction": "RIGHT",
      "strict": true,
      "follow": false,
      "element": { "type": "text", "text": "easy-poster", "fontSize": 24 }
    }
  ]
}
```

| 字段 | 说明 |
|---|---|
| `base` | 必填，完整元素节点，必须是可组合元素 |
| `children[].direction` | 必填，`IN`、`TOP`、`LEFT`、`RIGHT`、`BOTTOM` |
| `children[].strict` | 是否严格对齐，默认 `true` |
| `children[].follow` | 同方向追加时是否跟随前一个子元素，默认 `false` |
| `children[].element` | 必填，完整元素节点 |

`compose` 支持通用字段（`position`、`alpha` 等）；子元素不允许再嵌套 `repeat`（`repeat` 不是 `AbstractElement`）。

### 9.2 repeat

将可平铺元素按间隔或网格重复绘制。

```json
{
  "type": "repeat",
  "element": { "type": "text", "text": "WATERMARK", "fontSize": 20, "color": "#22000000" },
  "xInterval": 160,
  "yInterval": 120,
  "layout": { "rows": 4, "cols": 5, "margin": 10 }
}
```

| 字段 | 说明 |
|---|---|
| `element` | 必填，待平铺元素；必须是可平铺类型 |
| `xInterval` / `yInterval` | 水平/垂直间隔 |
| `layout` | `{ "rows": 4, "cols": 5, "margin": 10 }`，`rows`/`cols` 必填且大于 0，`margin` 可选 |

限制：

- `line` 与 `repeat` 自身不可平铺；
- `repeat` 不支持通用字段（无 `position`、`alpha` 等），位置由间隔与布局决定；`id` 与 `zIndex` 可用。

### 9.3 容器子元素

`container`、`flex`、`grid` 的 `children` 均可递归嵌套上述任意元素（包括其他容器）：

- 子元素绘制在容器内容区局部坐标系中，`container` 子元素的 `position` 相对内容区解析，且不会修改子元素自身的 `position` 配置；
- `flex` / `grid` 中参与流式布局的子元素忽略自身 `position`；编程 API 中 `LocalAbsolutePosition` 子元素不占用流位置，按内容区局部绝对坐标叠加绘制（模板的 `absolute` 定位属于普通流内定位，不触发出流，详见 8.14/8.15）；
- 容器的 `alpha < 1` 或 `rotate != 0` 时先离屏绘制到图层再整体合成；
- 嵌套过深（超过 32 层）会抛出 `PosterException`；
- 模板解析的 `line` 仍使用画布绝对坐标，放在容器内时需按自身语义使用。

## 10. 校验与错误

模板错误统一抛出 `TemplateException`（继承自 `PosterException`），`getPath()` 为定位路径，例如：

```text
elements[2].spans[1].fontSize
```

主要校验项：

- 模板版本必须为 `1`；
- `width` / `height` 必须大于 0；
- 必填字段（`type`、`text`/`spans`、`src`、`content`、图表 `categories`/`series`/`slices`/`data` 等）；
- 枚举名、颜色格式、`alpha` 范围；
- 互斥字段：`text`/`spans`、`radius`/`width+height`、`start+end`/`points`、Grid `columns/rows` 与 `cellWidth/cellHeight`；
- 文本扩展字段：`width`/`height`/`autoFit.targetHeight` 必须为数字且大于 0，否则报对应路径；`stroke` 必须为对象且仅允许 `color`/`width`，缺失或类型错误分别报 `stroke.color`/`stroke.width`，`width` 必须大于 0；竖排同时设置 `width`/`height`/`autoFit.targetHeight` 报对应路径的 `TemplateException`；`lineBreakStrategy` 必须为 `GREEDY` 或 `KNUTH_PLASS`，非法值报对应路径的 `TemplateException`；
- 图片增强字段：`fit` 必须为 `COVER`/`CONTAIN`/`TILE`/`FILL`（忽略大小写与下划线）；`cornerRadius` 必须为非负整数或四角对象且与 `clip`/`roundCorner` 互斥；`filter` 必须为对象且仅允许 `blurRadius`/`grayscale`/`brightness`/`contrast`，数值范围分别为 0–50、-1–1、-1–1；
- 容器校验：`width`/`height` 必填且大于 0，`padding` 非负且内容区大于 0，`border` 结构、`cornerRadius` 结构与 `clip` 布尔；
- Flex/Grid 校验：`gap >= 0`，枚举字段取值合法，`cellWidth`/`cellHeight` 成对且大于 0；
- `children` 必须为数组，每个子节点递归解码，错误路径拼接为 `elements[i].children[j].xxx`；
- 严格模式下的未知字段（元素级与嵌套对象级均校验）。

## 11. 模板导出

`PosterSerializer` 将对象导出为模板 JSON：

```java
PosterTemplate template = PosterSerializer.serialize(poster.getElements(), poster.getOptions());
String json = PosterSerializer.toJson(template);
String posterJson = PosterSerializer.toJson(poster);
```

可导出类型：

| type | 说明 |
|---|---|
| `text` | 始终输出 `spans`，块级样式按非空值输出，包含 `width`/`height`/`stroke`、`autoFit.targetHeight` 与非默认 `lineBreakStrategy` |
| `image` | 需要对象记录了 `source`（通过地址/文件构造或模板解析得到），否则抛出 `PosterException`；`fit` 仅在非默认 `FILL` 时输出，`cornerRadius` 非空时输出，`filter` 仅输出非默认字段；`cornerRadius` 与 `clip` 或旧 `roundCorner` 冲突时抛出 `PosterException` |
| `rectangle` | 输出尺寸、圆角与边框 |
| `circle` | 输出尺寸与边框 |
| `line` | 输出 `start`/`end` 或 `points`、线型、箭头与虚线 |
| `qrcode` | 输出内容与尺寸 |
| `fivePointedStar` | 由尺寸反推 `radius` |
| `regularPolygon` | 输出 `radius` 与 `edges` |
| `container` | 输出尺寸、`padding`、`border`、`cornerRadius`、`clip` 与递归 `children` |
| `flex` | 在 `container` 基础上输出非默认的 `direction`、`gap`、`justify`、`align`、`wrap` |
| `grid` | 在 `container` 基础上输出 `columns`/`rows` 或 `cellWidth`/`cellHeight`、`gap` 与非默认对齐 |

导出规则：

- `alpha = 1`、`rotate = 0`、空 `position`/`gradient`/`shadow` 不输出；
- `id` 非空时输出，`zIndex = 0` 不输出；
- 容器默认项省略：`padding = 0`、`clip = false`、`gap = 0`、`direction = ROW`、`justify = START`、`align = START`、`wrap = false` 等默认值不输出；
- 文本可选字段省略：未设置的 `width`/`height`/`stroke` 不输出，`autoFit` 仅在启用时输出，`targetHeight` 仅在设置时输出，`lineBreakStrategy` 仅在非默认 `GREEDY` 时输出；
- 图片可选字段省略：`fit = FILL` 不输出，`cornerRadius` 为空不输出，`filter` 为空或无有效调整时不输出，滤镜仅输出非默认字段；`crop`/`roundCorner` 因解析/构造时已改写像素，沿用既有规则不导出；
- 颜色统一输出为 `#RRGGBB`，带透明度时输出 `#AARRGGBB`；
- 图表（`barChart` 等）、`compose`、`repeat` 暂不支持导出，遇到时抛出 `PosterException`。

## 12. 完整示例

```json
{
  "version": 1,
  "width": 750,
  "height": 1000,
  "background": { "type": "gradient", "colors": ["#EAF2FF", "#FFFFFF"], "direction": "TOP_BOTTOM" },
  "elements": [
    {
      "type": "image",
      "src": "classpath:logo.png",
      "width": 120,
      "height": 120,
      "clip": { "shape": "CIRCLE" },
      "border": { "size": 4, "color": "#FFFFFF" },
      "position": { "mode": "relative", "anchor": "TOP_LEFT", "margin": { "left": 40, "top": 40 } }
    },
    {
      "type": "text",
      "text": "欢迎 ${name}",
      "fontSize": 44,
      "color": "#1F2D3D",
      "textAlign": "CENTER",
      "position": { "mode": "relative", "anchor": "TOP_CENTER", "margin": { "top": 70 } }
    },
    {
      "type": "text",
      "spans": [
        { "text": "Easy ", "fontSize": 20, "color": "#4E7DF0" },
        { "text": "Poster", "fontSize": 20, "color": "#FF6B6B", "underline": true }
      ],
      "position": { "mode": "relative", "anchor": "TOP_CENTER", "margin": { "top": 140 } }
    },
    {
      "type": "rectangle",
      "width": 300,
      "height": 160,
      "gradient": { "colors": ["#74A5FF", "#CEFF7E"], "direction": "LEFT_RIGHT" },
      "cornerRadius": 20,
      "position": { "mode": "relative", "anchor": "BOTTOM_CENTER", "margin": { "bottom": 150 } }
    },
    {
      "type": "line",
      "start": { "x": 60, "y": 620 },
      "end": { "x": 690, "y": 620 },
      "borderSize": 3,
      "color": "#4E7DF0",
      "lineStyle": "DASH",
      "arrow": { "direction": "END", "size": 12 }
    },
    {
      "type": "qrcode",
      "content": "https://github.com/jCodePorter/easy-poster",
      "width": 100,
      "height": 100,
      "position": { "mode": "relative", "anchor": "TOP_RIGHT", "margin": { "right": 40, "top": 40 } }
    }
  ]
}
```
