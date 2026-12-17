# easy-poster

简易海报制作工具，可以绘制图片、文本、矩形、圆形、二维码等元素。

# 1. 简介

## 1.1 背景

因为公司是做基于物联网设备的SaaS软件，涉及不少敏感证件信息、动态绘制宣传海报、设备二维码以及打印小程序后端服务等不少需要处理图片合成图片的地方。

本身基于Java进行图片合成不是什么高深技术，但是直接使用底层api进行封装也过于繁琐。因为本身系统上已经存在一套类似的组件，但是是属于高度定制化的，一部分专门用于绘制设备二维码，一部分专门用于绘制海报，而且代码还散落在各处，不方便统一维护，以及后续扩展。

因此站在巨人的肩膀上，按照自己想要的实现方式，在公司已有代码基础上，重新进行封装一套简易图片处理工具（命名为easy-poster，该项目名初衷是简化图片处理，由于本质上是在一个背景板上进行各种绘制，因此称之为画板）。

## 1.2 能做什么

设计思路是首先创建一个“画板”，然后在画板上面可以绘制文本、图片、矩形、圆形、线段等。

各元素均可以采用**相对定位**和**绝对定位**。定位模块经过统一处理后，都以各元素的外接矩形的左上角作为基准点进行绘制。

另外在项目中将各种基础元素，比如文本、图片等绘制归之于 basic
包下，完成基础的绘制。我在想，有了基础元素是否可以构建更为高级的元素呢？比如平铺，各基础元素的组合等。处理基础元素和高级元素，还额外添加了一些特殊的元素，比如五角星、正N边形等。

按照这个思路，目前已经完成了高级元素中的平铺元素、组合元素（组合各基础元素）等

## 1.3 项目引用
```xml
<dependency>
    <groupId>com.bytefuture</groupId>
    <artifactId>easy-poster</artifactId>
    <version>0.0.5.2</version>
</dependency>
```
更新的版本，请去maven中央仓库搜索

# 2. 示例代码

更多示例请参考 `test` 包下测试源码

## 2.1 文本展示

```java

@Test
public void testBasic() throws Exception {
    EasyPoster poster = new EasyPoster(500, 500);
    poster.addTextElement("正常文字")
            .setFontSize(25)
            .setFontColor(Color.red)
            // 以坐标点为待绘制元素的左上角顶点
            .setPosition(AbsolutePosition.of(CoordinatePoint.of(30, 0), Positions.TOP_LEFT));

    poster.addTextElement("旋转文字")
            .setFontSize(25)
            .setFontColor(Color.red)
            .setRotate(-30)
            .setPosition(AbsolutePosition.of(CoordinatePoint.of(30, 50), Positions.TOP_LEFT));

    poster.addTextElement("透明度为50%")
            .setFontSize(25)
            .setFontColor(Color.red)
            .setAlpha(0.5f)
            .setPosition(AbsolutePosition.of(CoordinatePoint.of(30, 100), Positions.TOP_LEFT));

    poster.asFile("png", "text_basic.png");
}
```

## 2.2 图片展示

```java
// 基本展示
@Test
public void testBasic() throws Exception {
    EasyPoster poster = new EasyPoster(500, 500);

    InputStream inputStream = ImageBasicTest.class.getClassLoader().getResourceAsStream("logo.png");
    BufferedImage read = ImageIO.read(inputStream);
    poster.addImageElement(read);
    poster.asFile("png", "img_basic.png");
}

// 相对位置
@Test
public void testRelativePosition() throws Exception {
    EasyPoster poster = new EasyPoster(600, 600);

    InputStream inputStream = ImageBasicTest.class.getClassLoader().getResourceAsStream("logo.png");
    BufferedImage read = ImageIO.read(inputStream);

    for (Positions position : Positions.values()) {
        poster.addImageElement(read)
                .setPosition(RelativePosition.of(position, Margin.of(10)));
    }
    poster.asFile("png", "img_position.png");
}
```

## 2.3 模板与多格式输出

0.3.0 起支持由模板 JSON 驱动渲染，并可输出 PNG、JPG、PDF。模板字段完整说明请参考 [docs/template-schema.md](docs/template-schema.md)。

**模板渲染：**

```java
String json = "{\"version\":1,\"width\":750,\"height\":1000,"
        + "\"background\":{\"type\":\"gradient\",\"colors\":[\"#EAF2FF\",\"#FFFFFF\"],"
        + "\"direction\":\"TOP_BOTTOM\"},"
        + "\"elements\":[{\"type\":\"text\",\"text\":\"欢迎 ${name}\",\"fontSize\":44,"
        + "\"position\":{\"mode\":\"relative\",\"anchor\":\"TOP_CENTER\","
        + "\"margin\":{\"top\":80}}}]}";

Map<String, Object> data = new HashMap<>();
data.put("name", "easy-poster");

PosterTemplate template = new TemplateParser().parse(json);
EasyPoster poster = TemplateRenderer.toPoster(template, data);
poster.asFile("png", "output/template.png");
poster.asFile("pdf", "output/template.pdf");
```

**画布背景与多格式输出：**

```java
PosterOptions options = PosterOptions.builder()
        .size(750, 1334)
        .dpi(150)
        .background(Backgrounds.image("classpath:bg.jpg", Fit.COVER))
        .build();

EasyPoster poster = new EasyPoster(options);
poster.addTextElement("标题").setFontSize(48);
poster.asFile("jpg", "output/poster.jpg");
byte[] pdf = poster.asBytes("pdf");
```

**模板导出：**

```java
String json = PosterSerializer.toJson(poster);
```

模板类型包括文本、图片、矩形、圆形、线段、二维码、五角星、正多边形、四种图表、`container`/`flex`/`grid` 容器，以及 `compose` 组合与 `repeat` 平铺。导出当前支持基础元素与 `container`/`flex`/`grid`（含递归 `children`），图表、`compose`、`repeat` 将在后续版本补齐。

## 2.4 布局容器

0.4.0 起支持 `ContainerElement`、`FlexContainer`、`GridContainer` 三种布局容器。容器以内容区左上角为局部坐标原点，支持 padding、背景/渐变、边框、圆角、裁剪、阴影、透明度和旋转，并可按 `zIndex` 稳定控制子元素绘制层级。

```java
// 通用容器
ContainerElement<?> container = ContainerElement.of(300, 160)
        .setPadding(Margin.of(16))
        .setColor(Color.decode("#F5F7FA"))
        .setBorderSize(2)
        .setBorderColor(Color.decode("#E5E7EB"))
        .setCornerRadius(CornerRadius.of(12))
        .setClipContent(true)
        .addChild(new RectangleElement(120, 60).setColor(Color.decode("#4E7DF0")));
poster.addElement(container);

// Flex 弹性布局
FlexContainer card = FlexContainer.of(670, 460)
        .setPadding(Margin.of(24))
        .setDirection(FlexDirection.COLUMN)
        .setGap(16)
        .setJustifyContent(JustifyContent.SPACE_BETWEEN)
        .setAlignItems(ItemAlign.CENTER)
        .setWrap(true);
card.addChild(poster.addTextElement("年度报告").setFontSize(32));
poster.addElement(card);

// Grid 网格布局
GridContainer grid = GridContainer.of(360, 180)
        .setColumns(3)
        .setGap(12)
        .setHorizontalAlign(ItemAlign.CENTER)
        .setVerticalAlign(ItemAlign.CENTER);
grid.addChild(new RectangleElement(60, 40).setColor(Color.decode("#FF6B6B")));
poster.addElement(grid);
```

- `FlexContainer` 支持 `ROW`/`COLUMN`、`gap`、`JustifyContent` 全部取值、`ItemAlign` 与 `wrap`；`LocalAbsolutePosition` 子元素不占用流位置，按内容区局部绝对坐标叠加；
- `GridContainer` 支持 `columns`/`rows` 行列模式或成对的 `cellWidth`/`cellHeight` 固定单元格模式，两种模式互斥，支持 `gap` 与单元格水平/垂直对齐；
- 模板中对应 `container`、`flex`、`grid` 类型，字段详见 [docs/template-schema.md](docs/template-schema.md)。

## 2.5 元素管理与绘制层级

0.4.0 起每个元素支持唯一 `id` 与 `zIndex`，画布提供增删改查 API；`zIndex` 越大越靠上，同值保持添加顺序，且渲染排序不改变 `getElements()` 的插入顺序。

```java
poster.addRectangleElement(220, 160)
        .setColor(Color.decode("#FF6B6B"))
        .setPosition(AbsolutePosition.of(Point.of(120, 100)))
        .setId("rect-high")
        .setZIndex(5);

IElement found = poster.getElement("rect-high");
List<IElement> cards = poster.findElements(e -> e.getId() != null && e.getId().startsWith("card"));
poster.updateElement("rect-high", e -> ((AbstractElement<?>) e).setAlpha(0.8f));
poster.replaceElement("rect-high", new RectangleElement(200, 140).setId("rect-high"));
poster.removeElement("rect-high");
poster.clearElements();
```

- `id` 在同一画布内唯一，重复添加或改名为已有 id 会抛出 `PosterException`；
- `replaceElement(id, replacement)` 保留原槽位并继承原元素 `id`。

## 2.6 文本增强（0.4.1）

0.4.1 起文本元素支持固定文本框、垂直对齐、宽×高多行自适应、高度溢出裁剪、阴影/描边、字体目录加载与可选断行策略。

**文本框、垂直对齐与高度溢出：**

```java
poster.addTextElement("这是一段需要在固定高度内居中并截断的多行说明文本")
        .setFontSize(32)
        .setWidth(420)
        .setHeight(140)
        .setLineHeight(44)
        .setTextAlign(TextAlign.CENTER)
        .setVerticalAlign(VerticalAlign.CENTER)
        .setMaxLines(3)
        .setTextOverflow(TextOverflow.ELLIPSIS);
```

**宽×高多行自适应：**

```java
poster.addTextElement("三行文本自动缩放后填满文本框")
        .setFontSize(64)
        .setVerticalAlign(VerticalAlign.CENTER)
        .setAutoFitText(420, 180, 16);
```

**阴影与描边：**

```java
poster.addTextElement("描边标题")
        .setFontSize(72)
        .setShadow(Shadow.of("#80000000", 6, 8, 12))
        .setTextStroke(TextStroke.of("#FFD54F", 4));
```

**字体目录加载与回退链：**

```java
EasyPoster poster = new EasyPoster(750, 1000);
poster.getConfig().setFontDir("/app/fonts");
poster.getConfig().setFontFallback(Arrays.asList("Noto Sans SC", "Source Han Sans SC"));
poster.addTextElement("服务端无系统字体也可渲染").setFontName("Noto Sans SC");
```

字体解析优先级为显式 `Font` → 请求 `fontName`（先字体目录注册表后系统字体）→ `fontFallback` 链 → `SansSerif` → `Dialog`；字体目录递归加载 `.ttf`/`.otf`，损坏字体跳过，非法目录抛异常。

**可选断行策略：**

```java
poster.addTextElement("甲乙丙丁戊己，庚辛壬癸子丑寅卯辰巳午未申酉戌亥")
        .setFontSize(22)
        .setLineHeight(34)
        .setWidth(132)
        .setLineBreakStrategy(LineBreakStrategy.KNUTH_PLASS);
```

默认 `LineBreakStrategy.GREEDY` 保持原有贪心断行；`KNUTH_PLASS` 提供全局最优断行与行首/行尾禁则规避，无解时回退贪心。模板字段详见 [docs/template-schema.md](docs/template-schema.md)，版本变更详见 [upgrade/v0.4.1.md](upgrade/v0.4.1.md)。

## 2.7 图片增强（0.4.2）

0.4.2 起图片元素支持 fit 适配、四角独立圆角与滤镜，统一图片加载链路并自动纠正 EXIF 方向，远程图片增加进程级缓存与 SSRF 校验。

**fit 适配与四角圆角：**

```java
poster.addImageElement("https://example.com/cover.jpg")
        .setSize(360, 240)
        .setFit(Fit.COVER)
        .setCornerRadius(CornerRadius.of(24, 24, 0, 0))
        .setPosition(AbsolutePosition.of(Point.of(40, 80)));
```

- `fit` 支持 `COVER`（铺满居中裁剪）、`CONTAIN`（完整显示，不足区域透明）、`TILE`（按源图尺寸平铺）、`FILL`（拉伸，默认保持旧版行为）；
- `cornerRadius` 在渲染期按四角独立半径裁剪，可与边框、阴影、蒙层、旋转、透明度组合；旧 `roundCorner` 与 `clip` 保持兼容；
- `setSize(width, height)` 显式指定目标框尺寸，不重采样源图。

**图片滤镜：**

```java
ImageElement photo = new ImageElement(new File("photo.jpg"))
        .setSize(320, 220)
        .setFit(Fit.COVER)
        .setFilter(ImageFilter.of()
                .setBlurRadius(2)
                .setGrayscale(true)
                .setBrightness(0.08F)
                .setContrast(0.15F));
poster.addElement(photo);
```

- 支持 `blurRadius`（0–50）、`grayscale`、`brightness`（-1–1）、`contrast`（-1–1），处理顺序固定为灰度 → 明暗 → 对比度 → 模糊；
- 滤镜在裁剪、蒙层与边框之前作用于图片图层；无有效滤镜时不进入离屏处理路径；
- 透明区域模糊在预乘 alpha 空间计算，避免黑边。

**EXIF 方向自动纠正与统一加载：**

- `ImageElement(String)`、`ImageElement(File)`、`ImageUtils.loadFile/loadUrl`、`ImageBackground` 与模板 `image` 节点统一走 `ImageLoader`，加载时自动读取 EXIF Orientation（1–8）并纠正方向；
- 内存图片构造 `ImageElement(BufferedImage)` 不读取 EXIF，避免二次旋转；
- 模板 `image` 节点新增 `fit`、`cornerRadius`、`filter` 字段，`cornerRadius` 与 `clip`/`roundCorner` 互斥，详见 [docs/template-schema.md](docs/template-schema.md)。

**远程图片校验与缓存：**

```java
BufferedImage remote = ImageUtils.loadUrl("https://example.com/a.jpg");
RemoteImageCache.invalidate("https://example.com/a.jpg");
RemoteImageCache.clear();
```

- 远程图片仅允许 `http`/`https`，禁止 userinfo、重定向与内网/回环/链路本地/IPv4-mapped 等地址；响应体限制 10MB，解码像素限制 5000 万；
- URL → `BufferedImage` 进程级有界缓存：默认 TTL 5 分钟、最多 256 条、总权重 64MB，LRU 淘汰与同 URL 并发单飞；失败不缓存；
- 缓存返回的 `BufferedImage` 视为只读共享对象，内置管线不会原地修改；如需修改请自行复制；
- 版本变更详见 [upgrade/v0.4.2.md](upgrade/v0.4.2.md)。

# 3. 迭代计划

## 3.1 未来规划

文本元素

- 支持下划线
- 支持自动换行
    - 换行文本对齐方式
- 支持渐变色
- 支持行高
- 支持文字间距
- 。。。

图片元素

- 支持设置圆角（0.4.2 已支持 `cornerRadius` 与旧 `roundCorner`）
- 支持设置模糊（0.4.2 已支持 `ImageFilter`）
- 。。。

以及支持更多的基础元素

## 3.2 更新记录

### 0.4.2

- 图片 fit 适配
  - `ImageElement` 新增 `setSize(width, height)`、`setFit(Fit)`，支持 `COVER`/`CONTAIN`/`TILE`/`FILL`，默认 `FILL` 保持旧版拉伸输出
- 四角独立圆角
  - 新增渲染期 `setCornerRadius(CornerRadius)` / `setCornerRadius(int)`，与边框、阴影、蒙层、旋转、透明度组合
- 图片滤镜
  - 新增 `ImageFilter`（`blurRadius`/`grayscale`/`brightness`/`contrast`）与链式 `setFilter`
  - 固定顺序灰度 → 明暗 → 对比度 → 模糊；透明边缘无黑边；参数变更自动失效合成缓存
- EXIF 方向纠正与统一加载
  - 新增 `ImageLoader` 统一文件/classpath/URL 加载；新增 `ExifOrientation` 自动纠正 Orientation 1–8
  - `ImageUtils`、`ImageBackground`、模板图片节点统一接入
- 远程图片校验与缓存
  - 新增 `RemoteImageCache` 进程级 TTL/LRU 缓存与并发单飞，支持 `clear()`/`invalidate(url)`
  - 补强 SSRF 校验（多地址、IPv4-mapped IPv6、禁止重定向、10MB 响应与 5000 万像素上限）
- 模板与导出
  - 图片模板新增 `fit`、`cornerRadius`、`filter`；`cornerRadius` 与 `clip`/`roundCorner` 互斥
  - `PosterSerializer` 导出非默认新字段并校验冲突
- 升级说明见 [upgrade/v0.4.2.md](upgrade/v0.4.2.md)

### 0.4.1

- 文本框与垂直对齐
  - 新增 `TextElement.setWidth` / `setHeight` 固定文本框与 `VerticalAlign` 框内垂直对齐
  - `textOverflow` 支持按文本框高度执行 `CLIP` / `ELLIPSIS` 与像素级裁剪
- 多行 autoFit
  - 新增 `setAutoFitText(targetWidth, targetHeight, minFontSize)` 宽×高字号搜索，支持多 Span 等比缩放
  - 旧两参 autoFit 不再永久改写元素 `fontSize`
- 文本阴影与描边
  - 新增 `TextStroke` 与链式 `setTextStroke`，文本 `shadow` 改为按字形轮廓绘制
  - 渐变、字间距、富文本与竖排均支持阴影/描边离屏合成
- 字体加载与回退链
  - 新增 `Config.fontDir` 递归加载 `.ttf`/`.otf`，`Config.fontFallback` 配置回退链
  - 图表标签字体统一走 `FontResolver`
- 断行策略
  - 新增 `LineBreakStrategy`（`GREEDY` 默认 / `KNUTH_PLASS`）与 `KnuthPlassTextSplitter`
- 模板与导出
  - 文本模板新增 `width`、`height`、`stroke`、`autoFit.targetHeight`、`lineBreakStrategy`
  - `PosterSerializer` 同步导出新字段，默认省略规则保持不变
- 升级说明见 [upgrade/v0.4.1.md](upgrade/v0.4.1.md)

### 0.4.0

- 布局容器
  - 新增通用容器 `ContainerElement`：padding、背景/渐变、边框、圆角、裁剪、阴影、alpha/rotate 离屏合成
  - 新增 `FlexContainer`：主轴/交叉轴布局、gap、justify、align、wrap
  - 新增 `GridContainer`：行列模式与固定单元格模式、gap、单元格对齐
  - 新增布局测量模型 `LayoutConstraints` / `LayoutContext` / `LayoutBox`，容器布局不修改子元素 `position`
- 元素管理
  - 元素支持 `id` 与 `zIndex`，新增 `getElement` / `findElements` / `removeElement` / `updateElement` / `replaceElement` / `clearElements`
  - 渲染按 `zIndex` 稳定排序，同值保持添加顺序，不改变元素列表顺序
- 模板扩展
  - 模板支持 `container` / `flex` / `grid` 类型与 `zIndex` 字段，支持递归 `children`
  - `PosterSerializer` 支持导出 `container` / `flex` / `grid`（含 `children`、`id`、`zIndex`）
- 升级说明见 [upgrade/v0.4.0.md](upgrade/v0.4.0.md)

### 0.3.0

- 模板化
  - `TemplateParser` 解析模板 JSON
  - `TemplateRenderer` 支持 `${key}` 数据绑定渲染
  - 支持文本、图片、矩形、圆形、线段、二维码、五角星、正多边形
  - 支持柱状图、折线图、饼图、漏斗图
  - 支持 `compose` 组合元素与 `repeat` 平铺元素
- 输出管线
  - 新增画布背景：白色、透明、纯色、图片、渐变
  - 新增 JPG/JPEG 与 PDF 输出
  - `PosterOptions` 支持尺寸、DPI、背景配置
- 模板导出
  - `PosterSerializer` 将基础元素导出为模板 JSON
- 升级说明见 [upgrade/v0.3.0.md](upgrade/v0.3.0.md)

### 0.2.1

- 图形元素增强
  - 圆形/矩形：边框颜色支持独立设置（`setBorderColor`）
  - 圆形/矩形：边框支持虚线样式（`setBorderStyle`）
  - 矩形：支持四角独立圆角（`setCornerRadius`）
  - 圆形/矩形/线段/图片：支持旋转（`setRotate`）
  - 圆形/矩形/线段/图片：支持透明度（`setAlpha`）修复
  - 圆形/矩形/线段/图片：支持阴影效果（`setShadow`）
- 线段元素增强
  - 支持箭头（`setArrow`）
  - 支持折线/多段线（传入 `List<Point>`）
  - 支持端点样式（`setLineCap`）
  - 支持渐变色
  - 支持自定义虚线样式（`setDashPattern`）
- 图片元素增强
  - 支持形状裁剪：圆形/圆角矩形（`setClipCircle`/`setClipRoundedRect`）
  - 支持边框（`setBorderSize`/`setBorderColor`）
  - 支持渐变蒙层（`setOverlayGradient`）
  - 旋转改为渲染级变换，不再修改原始图片
- 渐变增强
  - 支持径向渐变（`Gradient.radial()`）

### 0.1.0

- 文本元素
  - 纵向绘制
  - 渐变色
  - 最大行数以及文本缩略
- 移除全局配置的debug参数
- 移除老版本TextElement，将v2包TextElement升级为正式版

### 0.0.7

- 增强文本元素（代码在v2包下）
  - 富文本绘制
  - 文本增加不少效果
- 图表元素（功能验证）
  - 柱状图
  - 折线图
  - 饼图
  - 漏斗图

### 0.0.6 
- 文本元素
  - 增加根据宽度自适应调整字体大小功能
  - 自动折行文本拆分优化

### 0.0.5.2
- 解决文本自动换行不根据position属性的bug
- 解决debug模式空指针bug
- 文本颜色支持字符串

### 0.0.5

- 代码结构调整，部分类重命名
- 全局设置
    - debug模式：绘制各元素的边框
    - 全局字体样式，文本基线
- 新增元素
    - 支持二维码元素（可选）
- 修改项目名和包名

### 0.0.4

- 代码优化

### 0.0.3

- 功能优化
    - 图片动作处理优化
    - 圆形、矩形设置线宽后逻辑优化
- 新增元素支持
    - 增加线段
    - 组合元素（alpha）
    - 正N边形
- 增加渐变支持
    - 文本
    - 矩形
    - 圆形
- 文本功能优化
    - 支持设置删除线

### 0.0.2

- 元素支持
    - 矩形
    - 圆形
    - 五角星
- 文本
    - 增加自动换行（alpha）
    - 支持行高
- 代码优化
  - 增加抽象类[AbstractDimensionElement.java](src%2Fmain%2Fjava%2Fcom%2Faugrain%2Feasy%2Fposter%2Felement%2FAbstractDimensionElement.java)完成具有明确宽高的元素的尺寸计算

# 4. 联系作者

邮箱：jcodeporter@gmail.com

# 5. 项目协议

本项目采用Apache License Version 2.0协议
