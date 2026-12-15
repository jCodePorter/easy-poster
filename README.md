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

模板类型包括文本、图片、矩形、圆形、线段、二维码、五角星、正多边形、四种图表，以及 `compose` 组合与 `repeat` 平铺。导出当前支持基础元素，图表与嵌套元素将在后续版本补齐。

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

- 支持设置圆角
- 支持设置模糊
- 。。。

以及支持更多的基础元素

## 3.2 更新记录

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
