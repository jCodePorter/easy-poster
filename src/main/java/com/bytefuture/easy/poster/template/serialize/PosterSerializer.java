package com.bytefuture.easy.poster.template.serialize;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.basic.CircleElement;
import com.bytefuture.easy.poster.element.basic.ImageElement;
import com.bytefuture.easy.poster.element.basic.LineElement;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.style.BaseTextStyle;
import com.bytefuture.easy.poster.element.basic.text.style.LineBreakStrategy;
import com.bytefuture.easy.poster.element.basic.text.style.TextBlockStyle;
import com.bytefuture.easy.poster.element.advance.ContainerElement;
import com.bytefuture.easy.poster.element.advance.FlexContainer;
import com.bytefuture.easy.poster.element.advance.GridContainer;
import com.bytefuture.easy.poster.element.special.FivePointedStarElement;
import com.bytefuture.easy.poster.element.special.QrCodeElement;
import com.bytefuture.easy.poster.element.special.RegularPolygonElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.Position;
import com.bytefuture.easy.poster.geometry.RelativePosition;
import com.bytefuture.easy.poster.model.ClipShape;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.FlexDirection;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.GradientType;
import com.bytefuture.easy.poster.model.ImageFilter;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.JustifyContent;
import com.bytefuture.easy.poster.model.Shadow;
import com.bytefuture.easy.poster.model.TextSpan;
import com.bytefuture.easy.poster.model.TextStroke;
import com.bytefuture.easy.poster.options.Background;
import com.bytefuture.easy.poster.options.Fit;
import com.bytefuture.easy.poster.options.GradientBackground;
import com.bytefuture.easy.poster.options.ImageBackground;
import com.bytefuture.easy.poster.options.PosterOptions;
import com.bytefuture.easy.poster.options.SolidBackground;
import com.bytefuture.easy.poster.options.TransparentBackground;
import com.bytefuture.easy.poster.template.BackgroundNode;
import com.bytefuture.easy.poster.template.ElementNode;
import com.bytefuture.easy.poster.template.GradientNode;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.ShadowNode;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 海报模板序列化器，将元素对象导出为模板结构
 *
 * @author biaoy
 * @since 0.3.0
 */
public final class PosterSerializer {

    /**
     * 模板 JSON 映射器，空字段不输出
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .setSerializationInclusion(JsonInclude.Include.NON_NULL);

    private PosterSerializer() {
    }

    /**
     * 将元素与画布配置序列化为模板
     *
     * @param elements 元素列表
     * @param options  画布配置
     * @return 海报模板
     */
    public static PosterTemplate serialize(List<IElement> elements, PosterOptions options) {
        if (options == null) {
            throw new PosterException("poster options can not be null");
        }
        PosterTemplate template = new PosterTemplate();
        template.setWidth(options.getWidth());
        template.setHeight(options.getHeight());
        template.setBackground(toBackgroundNode(options.getBackground()));
        List<ElementNode> nodes = new ArrayList<>();
        if (elements != null) {
            for (IElement element : elements) {
                nodes.add(encodeElement(element));
            }
        }
        template.setElements(nodes);
        return template;
    }

    /**
     * 将海报导出为模板 JSON
     *
     * @param poster 海报
     * @return 模板 JSON
     */
    public static String toJson(EasyPoster poster) {
        if (poster == null) {
            throw new PosterException("poster can not be null");
        }
        return toJson(serialize(poster.getElements(), poster.getOptions()));
    }

    /**
     * 将模板输出为 JSON
     *
     * @param template 海报模板
     * @return 模板 JSON
     */
    public static String toJson(PosterTemplate template) {
        if (template == null) {
            throw new PosterException("template can not be null");
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(template);
        } catch (Exception e) {
            throw new PosterException("failed to serialize template", e);
        }
    }

    private static ElementNode encodeElement(IElement element) {
        if (element == null) {
            throw new PosterException("element can not be null");
        }
        ElementNode node = new ElementNode();
        if (element instanceof TextElement) {
            node.setType("text");
            encodeText((TextElement) element, node);
        } else if (element instanceof ImageElement) {
            node.setType("image");
            encodeImage((ImageElement) element, node);
        } else if (element instanceof RectangleElement) {
            node.setType("rectangle");
            encodeRectangle((RectangleElement) element, node);
        } else if (element instanceof CircleElement) {
            node.setType("circle");
            encodeCircle((CircleElement) element, node);
        } else if (element instanceof LineElement) {
            node.setType("line");
            encodeLine((LineElement) element, node);
        } else if (element instanceof QrCodeElement) {
            node.setType("qrcode");
            encodeQrCode((QrCodeElement) element, node);
        } else if (element instanceof FivePointedStarElement) {
            node.setType("fivePointedStar");
            encodeFivePointedStar((FivePointedStarElement) element, node);
        } else if (element instanceof RegularPolygonElement) {
            node.setType("regularPolygon");
            encodeRegularPolygon((RegularPolygonElement) element, node);
        } else if (element instanceof FlexContainer) {
            // Flex/Grid 继承自 ContainerElement，必须先于通用容器判断
            node.setType("flex");
            encodeContainer((FlexContainer) element, node);
            encodeFlex((FlexContainer) element, node);
        } else if (element instanceof GridContainer) {
            node.setType("grid");
            encodeContainer((GridContainer) element, node);
            encodeGrid((GridContainer) element, node);
        } else if (element instanceof ContainerElement) {
            node.setType("container");
            encodeContainer((ContainerElement<?>) element, node);
        } else {
            throw new PosterException("element type is not supported for export: "
                    + element.getClass().getSimpleName());
        }
        encodeCommon((AbstractElement<?>) element, node);
        return node;
    }

    private static void encodeText(TextElement element, ElementNode node) {
        TextBlockStyle blockStyle = element.getBlockStyle();
        if (blockStyle.getColor() != null) {
            node.setColor(toHex(blockStyle.getColor()));
        }
        TextSpan[] spans = element.getTextSpans().toArray(new TextSpan[0]);
        List<Map<String, Object>> spanNodes = new ArrayList<>();
        for (TextSpan span : spans) {
            spanNodes.add(encodeSpan(span));
        }
        node.getProperties().put("spans", spanNodes);

        BaseTextStyle style = blockStyle;
        putIfNotNull(node, "fontName", style.getFontName());
        putIfNotNull(node, "fontStyle", style.getFontStyle());
        putIfNotNull(node, "fontSize", style.getFontSize());
        putIfNotNull(node, "letterSpacing", style.getLetterSpacing());
        putIfNotNull(node, "underline", style.getUnderline());
        putIfNotNull(node, "strikeThrough", style.getStrikeThrough());
        if (blockStyle.getTextAlign() != null) {
            putIfNotNull(node, "textAlign", blockStyle.getTextAlign().name());
        }
        if (blockStyle.getBaseLine() != null) {
            putIfNotNull(node, "baseLine", blockStyle.getBaseLine().name());
        }
        if (blockStyle.getMaxTextWidth() > 0) {
            node.getProperties().put("maxTextWidth", blockStyle.getMaxTextWidth());
        }
        putIfNotNull(node, "lineHeight", blockStyle.getLineHeight());
        putIfNotNull(node, "maxLines", blockStyle.getMaxLines());
        if (blockStyle.getTextOverflow() != null) {
            putIfNotNull(node, "textOverflow", blockStyle.getTextOverflow().name());
        }
        if (blockStyle.getWritingMode() != null) {
            putIfNotNull(node, "writingMode", blockStyle.getWritingMode().name());
        }
        if (blockStyle.getColumnDirection() != null) {
            putIfNotNull(node, "columnDirection", blockStyle.getColumnDirection().name());
        }
        putIfNotNull(node, "maxVerticalWidth", blockStyle.getMaxVerticalWidth());
        if (blockStyle.getVerticalAlign() != null) {
            putIfNotNull(node, "verticalAlign", blockStyle.getVerticalAlign().name());
        }
        putIfNotNull(node, "columnSpacing", blockStyle.getColumnSpacing());
        if (blockStyle.getLineBreakStrategy() != null
                && blockStyle.getLineBreakStrategy() != LineBreakStrategy.GREEDY) {
            node.getProperties().put("lineBreakStrategy", blockStyle.getLineBreakStrategy().name());
        }
        putIfNotNull(node, "width", blockStyle.getWidth());
        putIfNotNull(node, "height", blockStyle.getHeight());
        TextStroke stroke = blockStyle.getStroke();
        if (stroke != null) {
            Map<String, Object> strokeNode = new LinkedHashMap<>();
            strokeNode.put("color", toHex(stroke.getColor()));
            strokeNode.put("width", stroke.getWidth());
            node.getProperties().put("stroke", strokeNode);
        }
        if (blockStyle.isAutoFitText()) {
            Map<String, Object> autoFit = new LinkedHashMap<>();
            autoFit.put("targetWidth", blockStyle.getAutoFitTargetWidth());
            if (blockStyle.getAutoFitTargetHeight() != null) {
                autoFit.put("targetHeight", blockStyle.getAutoFitTargetHeight());
            }
            autoFit.put("minFontSize", blockStyle.getAutoFitMinFontSize());
            node.getProperties().put("autoFit", autoFit);
        }
    }

    private static Map<String, Object> encodeSpan(TextSpan span) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("text", span.getText());
        BaseTextStyle style = span.getSpanStyle();
        if (style != null) {
            if (style.getColor() != null) {
                map.put("color", toHex(style.getColor()));
            }
            putIfNotNull(map, "fontName", style.getFontName());
            putIfNotNull(map, "fontStyle", style.getFontStyle());
            putIfNotNull(map, "fontSize", style.getFontSize());
            putIfNotNull(map, "underline", style.getUnderline());
            putIfNotNull(map, "strikeThrough", style.getStrikeThrough());
            putIfNotNull(map, "letterSpacing", style.getLetterSpacing());
            if (style.getBackgroundColor() != null) {
                map.put("backgroundColor", toHex(style.getBackgroundColor()));
            }
            putIfNotNull(map, "backgroundPadding", style.getBackgroundPadding());
            putIfNotNull(map, "backgroundRadius", style.getBackgroundRadius());
        }
        return map;
    }

    private static void encodeImage(ImageElement element, ElementNode node) {
        if (element.getSource() == null || element.getSource().trim().isEmpty()) {
            throw new PosterException("image element source is required for export");
        }
        node.getProperties().put("src", element.getSource());
        node.getProperties().put("width", element.getWidth());
        node.getProperties().put("height", element.getHeight());
        if (element.getFit() != null && element.getFit() != Fit.FILL) {
            node.getProperties().put("fit", element.getFit().name());
        }
        if (element.getCornerRadius() != null) {
            if (element.getClipShape() != null || element.isLegacyRoundCornerApplied()) {
                throw new PosterException(
                        "image cornerRadius can not be exported together with clip or roundCorner");
            }
            node.getProperties().put("cornerRadius", toCornerRadius(element.getCornerRadius()));
        }
        if (element.getFilter() != null && !element.getFilter().isNoop()) {
            node.getProperties().put("filter", toFilterMap(element.getFilter()));
        }
        if (element.getClipShape() != null) {
            Map<String, Object> clip = new LinkedHashMap<>();
            clip.put("shape", element.getClipShape().name());
            if (element.getClipShape() == ClipShape.ROUNDED_RECT) {
                clip.put("radius", element.getClipRadius());
            }
            node.getProperties().put("clip", clip);
        }
        Map<String, Object> border = encodeBorder(element.getBorderSize(), element.getBorderColor(), null);
        putIfNotNull(node, "border", border);
        if (element.getOverlayGradient() != null) {
            node.getProperties().put("overlayGradient", toGradientMap(element.getOverlayGradient()));
        }
    }

    private static Map<String, Object> toFilterMap(ImageFilter filter) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (filter.getBlurRadius() > 0) {
            map.put("blurRadius", filter.getBlurRadius());
        }
        if (filter.isGrayscale()) {
            map.put("grayscale", true);
        }
        if (filter.getBrightness() != 0F) {
            map.put("brightness", filter.getBrightness());
        }
        if (filter.getContrast() != 0F) {
            map.put("contrast", filter.getContrast());
        }
        return map;
    }

    private static void encodeRectangle(RectangleElement element, ElementNode node) {
        node.getProperties().put("width", element.getWidth());
        node.getProperties().put("height", element.getHeight());
        if (element.getArcWidth() > 0 || element.getArcHeight() > 0) {
            node.getProperties().put("arcWidth", (int) element.getArcWidth());
            node.getProperties().put("arcHeight", (int) element.getArcHeight());
        }
        CornerRadius cornerRadius = element.getCornerRadius();
        if (cornerRadius != null) {
            node.getProperties().put("cornerRadius", toCornerRadius(cornerRadius));
        }
        Map<String, Object> border = encodeBorder(element.getBorderSize(), element.getBorderColor(),
                element.getBorderStyle() == null ? null : element.getBorderStyle().name());
        putIfNotNull(node, "border", border);
    }

    private static void encodeCircle(CircleElement element, ElementNode node) {
        node.getProperties().put("width", element.getWidth());
        node.getProperties().put("height", element.getHeight());
        Map<String, Object> border = encodeBorder(element.getBorderSize(), element.getBorderColor(),
                element.getBorderStyle() == null ? null : element.getBorderStyle().name());
        putIfNotNull(node, "border", border);
    }

    private static void encodeLine(LineElement element, ElementNode node) {
        if (element.getPoints() != null) {
            List<Map<String, Object>> points = new ArrayList<>();
            for (Point point : element.getPoints()) {
                points.add(toPointMap(point));
            }
            node.getProperties().put("points", points);
        } else {
            node.getProperties().put("start", toPointMap(element.getStart()));
            node.getProperties().put("end", toPointMap(element.getEnd()));
        }
        if (element.getBorderSize() != 1) {
            node.getProperties().put("borderSize", element.getBorderSize());
        }
        putIfNotNull(node, "lineStyle", element.getLineStyle() == null ? null : element.getLineStyle().name());
        putIfNotNull(node, "lineCap", element.getLineCap() == null ? null : element.getLineCap().name());
        if (element.getArrowDirection() != null) {
            Map<String, Object> arrow = new LinkedHashMap<>();
            arrow.put("direction", element.getArrowDirection().name());
            arrow.put("size", element.getArrowSize());
            node.getProperties().put("arrow", arrow);
        }
        if (element.getDashPattern() != null) {
            node.getProperties().put("dashPattern", element.getDashPattern());
        }
    }

    private static void encodeQrCode(QrCodeElement element, ElementNode node) {
        node.getProperties().put("content", element.getContent());
        node.getProperties().put("width", element.getWidth());
        node.getProperties().put("height", element.getHeight());
    }

    private static void encodeFivePointedStar(FivePointedStarElement element, ElementNode node) {
        node.getProperties().put("radius", element.getWidth() / 2);
        if (element.getBorderSize() > 0) {
            node.getProperties().put("borderSize", element.getBorderSize());
        }
    }

    private static void encodeRegularPolygon(RegularPolygonElement element, ElementNode node) {
        node.getProperties().put("radius", element.getWidth() / 2);
        node.getProperties().put("edges", element.getEdges());
    }

    private static void encodeContainer(ContainerElement<?> element, ElementNode node) {
        node.getProperties().put("width", element.getWidth());
        node.getProperties().put("height", element.getHeight());
        Margin padding = element.getPadding();
        // 全为 0 的 padding 不输出，保持导出模板精简
        if (padding != null && (padding.getMarginLeft() != 0 || padding.getMarginTop() != 0
                || padding.getMarginRight() != 0 || padding.getMarginBottom() != 0)) {
            node.getProperties().put("padding", toMarginValue(padding));
        }
        CornerRadius cornerRadius = element.getCornerRadius();
        if (cornerRadius != null) {
            node.getProperties().put("cornerRadius", toCornerRadius(cornerRadius));
        }
        Map<String, Object> border = encodeBorder(element.getBorderSize(), element.getBorderColor(),
                element.getBorderStyle() == null ? null : element.getBorderStyle().name());
        putIfNotNull(node, "border", border);
        if (element.isClipContent()) {
            node.getProperties().put("clip", true);
        }
        List<ElementNode> children = new ArrayList<>();
        for (AbstractElement<?> child : element.getChildren()) {
            children.add(encodeElement(child));
        }
        if (!children.isEmpty()) {
            node.getProperties().put("children", children);
        }
    }

    private static void encodeFlex(FlexContainer element, ElementNode node) {
        // 仅输出与默认值不同的字段，减少模板冗余
        if (element.getDirection() != null && element.getDirection() != FlexDirection.ROW) {
            node.getProperties().put("direction", element.getDirection().name());
        }
        if (element.getGap() > 0) {
            node.getProperties().put("gap", element.getGap());
        }
        if (element.getJustifyContent() != null && element.getJustifyContent() != JustifyContent.START) {
            node.getProperties().put("justify", element.getJustifyContent().name());
        }
        if (element.getAlignItems() != null && element.getAlignItems() != ItemAlign.START) {
            node.getProperties().put("align", element.getAlignItems().name());
        }
        if (element.isWrap()) {
            node.getProperties().put("wrap", true);
        }
    }

    private static void encodeGrid(GridContainer element, ElementNode node) {
        // 仅输出与默认值不同的字段，减少模板冗余
        putIfNotNull(node, "columns", element.getColumns());
        putIfNotNull(node, "rows", element.getRows());
        putIfNotNull(node, "cellWidth", element.getCellWidth());
        putIfNotNull(node, "cellHeight", element.getCellHeight());
        if (element.getGap() > 0) {
            node.getProperties().put("gap", element.getGap());
        }
        if (element.getHorizontalAlign() != null && element.getHorizontalAlign() != ItemAlign.START) {
            node.getProperties().put("horizontalAlign", element.getHorizontalAlign().name());
        }
        if (element.getVerticalAlign() != null && element.getVerticalAlign() != ItemAlign.START) {
            node.getProperties().put("verticalAlign", element.getVerticalAlign().name());
        }
    }

    private static Object toMarginValue(Margin margin) {
        // 四边相等时压缩为单个数字，否则按对象输出
        if (margin.getMarginLeft() == margin.getMarginTop()
                && margin.getMarginLeft() == margin.getMarginRight()
                && margin.getMarginLeft() == margin.getMarginBottom()) {
            return margin.getMarginLeft();
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("left", margin.getMarginLeft());
        map.put("top", margin.getMarginTop());
        map.put("right", margin.getMarginRight());
        map.put("bottom", margin.getMarginBottom());
        return map;
    }

    private static void encodeCommon(AbstractElement<?> element, ElementNode node) {
        // 未设置 id 或使用默认 zIndex 时不输出
        if (element.getId() != null) {
            node.setId(element.getId());
        }
        if (element.getZIndex() != 0) {
            node.setZIndex(element.getZIndex());
        }
        if (element.getPosition() != null) {
            node.setPosition(toPositionNode(element.getPosition()));
        }
        if (element.getAlpha() != 1F) {
            node.setAlpha(element.getAlpha());
        }
        if (element.getRotate() != 0) {
            node.setRotate(element.getRotate());
        }
        if (node.getColor() == null && element.getColor() != null) {
            node.setColor(toHex(element.getColor()));
        }
        if (element.getGradient() != null) {
            node.setGradient(toGradientNode(element.getGradient()));
        }
        if (element.getShadow() != null) {
            node.setShadow(toShadowNode(element.getShadow()));
        }
    }

    private static BackgroundNode toBackgroundNode(Background background) {
        if (background instanceof TransparentBackground) {
            BackgroundNode node = new BackgroundNode();
            node.setType("transparent");
            return node;
        }
        if (background instanceof SolidBackground) {
            BackgroundNode node = new BackgroundNode();
            node.setType("solid");
            node.setColor(toHex(((SolidBackground) background).getColor()));
            return node;
        }
        if (background instanceof ImageBackground) {
            ImageBackground imageBackground = (ImageBackground) background;
            BackgroundNode node = new BackgroundNode();
            node.setType("image");
            node.setSrc(imageBackground.getSrc());
            node.setFit(imageBackground.getFit() == null ? null : imageBackground.getFit().name());
            return node;
        }
        if (background instanceof GradientBackground) {
            Gradient gradient = ((GradientBackground) background).getGradient();
            BackgroundNode node = new BackgroundNode();
            node.setType("gradient");
            node.setColors(toHexArray(gradient.getColors()));
            node.setDirection(gradient.getDirection() == null ? null : gradient.getDirection().name());
            node.setGradientType(toGradientType(gradient));
            node.setFractions(gradient.getConfiguredFractions());
            return node;
        }
        throw new PosterException("background type is not supported for export: "
                + (background == null ? "null" : background.getClass().getSimpleName()));
    }

    private static ObjectNode toPositionNode(Position position) {
        ObjectNode node = OBJECT_MAPPER.createObjectNode();
        if (position instanceof RelativePosition) {
            RelativePosition relative = (RelativePosition) position;
            node.put("mode", "relative");
            if (relative.getDirection() != null) {
                node.put("anchor", relative.getDirection().name());
            }
            Margin margin = relative.getMargin();
            if (margin != null) {
                ObjectNode marginNode = node.putObject("margin");
                marginNode.put("left", margin.getMarginLeft());
                marginNode.put("top", margin.getMarginTop());
                marginNode.put("right", margin.getMarginRight());
                marginNode.put("bottom", margin.getMarginBottom());
            }
            return node;
        }
        if (position instanceof AbsolutePosition) {
            AbsolutePosition absolute = (AbsolutePosition) position;
            node.put("mode", "absolute");
            node.put("x", absolute.getPoint().getX());
            node.put("y", absolute.getPoint().getY());
            if (absolute.getDirection() != null) {
                node.put("anchor", absolute.getDirection().name());
            }
            return node;
        }
        throw new PosterException("position type is not supported for export: "
                + position.getClass().getSimpleName());
    }

    private static GradientNode toGradientNode(Gradient gradient) {
        GradientNode node = new GradientNode();
        node.setColors(toHexArray(gradient.getColors()));
        node.setDirection(gradient.getDirection() == null ? null : gradient.getDirection().name());
        node.setType(toGradientType(gradient));
        node.setFractions(gradient.getConfiguredFractions());
        return node;
    }

    private static Map<String, Object> toGradientMap(Gradient gradient) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("colors", toHexArray(gradient.getColors()));
        map.put("direction", gradient.getDirection() == null ? null : gradient.getDirection().name());
        map.put("type", toGradientType(gradient));
        if (gradient.getConfiguredFractions() != null) {
            map.put("fractions", gradient.getConfiguredFractions());
        }
        return map;
    }

    private static String toGradientType(Gradient gradient) {
        return gradient.getGradientType() == null ? GradientType.LINEAR.name()
                : gradient.getGradientType().name();
    }

    private static ShadowNode toShadowNode(Shadow shadow) {
        ShadowNode node = new ShadowNode();
        node.setColor(toHex(shadow.getColor()));
        node.setOffsetX(shadow.getOffsetX());
        node.setOffsetY(shadow.getOffsetY());
        node.setBlurRadius(shadow.getBlurRadius());
        return node;
    }

    private static Map<String, Object> toPointMap(Point point) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("x", point.getX());
        map.put("y", point.getY());
        return map;
    }

    private static Object toCornerRadius(CornerRadius radius) {
        if (radius.getTopLeft() == radius.getTopRight()
                && radius.getTopLeft() == radius.getBottomRight()
                && radius.getTopLeft() == radius.getBottomLeft()) {
            return radius.getTopLeft();
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("topLeft", radius.getTopLeft());
        map.put("topRight", radius.getTopRight());
        map.put("bottomRight", radius.getBottomRight());
        map.put("bottomLeft", radius.getBottomLeft());
        return map;
    }

    private static Map<String, Object> encodeBorder(double size, Color color, String style) {
        if (size <= 0 && color == null && style == null) {
            return null;
        }
        Map<String, Object> border = new LinkedHashMap<>();
        border.put("size", (int) size);
        if (color != null) {
            border.put("color", toHex(color));
        }
        if (style != null) {
            border.put("style", style);
        }
        return border;
    }

    private static String[] toHexArray(Color[] colors) {
        String[] result = new String[colors.length];
        for (int i = 0; i < colors.length; i++) {
            result[i] = toHex(colors[i]);
        }
        return result;
    }

    private static String toHex(Color color) {
        if (color == null) {
            return null;
        }
        if (color.getAlpha() == 255) {
            return String.format(Locale.ROOT, "#%02X%02X%02X",
                    color.getRed(), color.getGreen(), color.getBlue());
        }
        return String.format(Locale.ROOT, "#%02X%02X%02X%02X",
                color.getAlpha(), color.getRed(), color.getGreen(), color.getBlue());
    }

    private static void putIfNotNull(ElementNode node, String key, Object value) {
        if (value != null) {
            node.getProperties().put(key, value);
        }
    }

    private static void putIfNotNull(Map<String, Object> map, String key, Object value) {
        if (value != null) {
            map.put(key, value);
        }
    }
}
