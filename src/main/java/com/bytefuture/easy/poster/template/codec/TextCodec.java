package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.style.BaseTextStyle;
import com.bytefuture.easy.poster.element.basic.text.style.TextBlockStyle;
import com.bytefuture.easy.poster.element.basic.text.style.TextOverflow;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.model.BaseLine;
import com.bytefuture.easy.poster.model.ColumnDirection;
import com.bytefuture.easy.poster.model.TextAlign;
import com.bytefuture.easy.poster.model.TextSpan;
import com.bytefuture.easy.poster.model.VerticalAlign;
import com.bytefuture.easy.poster.model.WritingMode;
import com.bytefuture.easy.poster.template.ColorParser;
import com.bytefuture.easy.poster.template.ElementNode;

import java.util.List;
import java.util.Map;

/**
 * 文本元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class TextCodec implements ElementCodec {

    /**
     * 文本元素专属字段
     */
    private static final String[] KEYS = {
            "text", "spans", "fontName", "fontStyle", "fontSize", "textAlign", "baseLine",
            "maxTextWidth", "lineHeight", "maxLines", "textOverflow", "letterSpacing",
            "underline", "strikeThrough", "writingMode", "columnDirection", "maxVerticalWidth",
            "verticalAlign", "columnSpacing", "autoFit"
    };

    /**
     * 文本片段专属字段
     */
    private static final String[] SPAN_KEYS = {
            "text", "fontName", "fontStyle", "fontSize", "color", "underline", "strikeThrough",
            "letterSpacing", "backgroundColor", "backgroundPadding", "backgroundRadius"
    };

    @Override
    public String type() {
        return "text";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, KEYS);

        String text = ElementSupport.optionalString(node, "text", path);
        List<Object> spans = ElementSupport.optionalList(node, "spans", path);
        if (text != null && spans != null) {
            throw new TemplateException(path, "text and spans are mutually exclusive");
        }
        if (text == null && spans == null) {
            throw new TemplateException(path + ".text", "text or spans is required");
        }

        TextElement element;
        if (spans != null) {
            element = new TextElement(parseSpans(spans, context));
        } else {
            element = new TextElement(text);
        }
        ElementSupport.applyCommon(element, node, context);
        applyBlockStyle(element, node, context);
        return element;
    }

    private TextSpan[] parseSpans(List<Object> spans, DecodeContext context) {
        if (spans.isEmpty()) {
            throw new TemplateException(context.getPath() + ".spans", "spans can not be empty");
        }
        TextSpan[] result = new TextSpan[spans.size()];
        for (int i = 0; i < spans.size(); i++) {
            String path = context.getPath() + ".spans[" + i + "]";
            Object item = spans.get(i);
            if (!(item instanceof Map)) {
                throw new TemplateException(path, "span must be an object");
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> spanMap = (Map<String, Object>) item;
            ElementSupport.checkMapKeys(spanMap, path, context, SPAN_KEYS);

            Object spanText = spanMap.get("text");
            if (!(spanText instanceof String)) {
                throw new TemplateException(path + ".text", "field is required and must be a string");
            }
            TextSpan span = TextSpan.of((String) spanText, new BaseTextStyle());
            String color = mapString(spanMap, "color", path);
            if (color != null) {
                span.setColor(ColorParser.parse(color, path + ".color"));
            }
            String fontName = mapString(spanMap, "fontName", path);
            if (fontName != null) {
                span.setFontName(fontName);
            }
            Integer fontStyle = mapInt(spanMap, "fontStyle", path);
            if (fontStyle != null) {
                span.setFontStyle(fontStyle);
            }
            Integer fontSize = mapInt(spanMap, "fontSize", path);
            if (fontSize != null) {
                span.setFontSize(fontSize);
            }
            Boolean underline = mapBoolean(spanMap, "underline", path);
            if (underline != null) {
                span.setUnderline(underline);
            }
            Boolean strikeThrough = mapBoolean(spanMap, "strikeThrough", path);
            if (strikeThrough != null) {
                span.setStrikeThrough(strikeThrough);
            }
            Integer letterSpacing = mapInt(spanMap, "letterSpacing", path);
            if (letterSpacing != null) {
                span.setLetterSpacing(letterSpacing);
            }
            String backgroundColor = mapString(spanMap, "backgroundColor", path);
            if (backgroundColor != null) {
                span.setBackgroundColor(ColorParser.parse(backgroundColor, path + ".backgroundColor"));
            }
            Integer backgroundPadding = mapInt(spanMap, "backgroundPadding", path);
            if (backgroundPadding != null) {
                span.setBackgroundPadding(backgroundPadding);
            }
            Integer backgroundRadius = mapInt(spanMap, "backgroundRadius", path);
            if (backgroundRadius != null) {
                span.setBackgroundRadius(backgroundRadius);
            }
            result[i] = span;
        }
        return result;
    }

    private String mapString(Map<String, Object> map, String key, String path) {
        return ElementSupport.toStringValue(map.get(key), path + "." + key);
    }

    private Integer mapInt(Map<String, Object> map, String key, String path) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof Number)) {
            throw new TemplateException(path + "." + key, "field must be a number");
        }
        return ((Number) value).intValue();
    }

    private Boolean mapBoolean(Map<String, Object> map, String key, String path) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof Boolean)) {
            throw new TemplateException(path + "." + key, "field must be a boolean");
        }
        return (Boolean) value;
    }

    private void applyBlockStyle(TextElement element, ElementNode node, DecodeContext context) {
        String path = context.getPath();
        TextBlockStyle blockStyle = element.getBlockStyle();

        String fontName = ElementSupport.optionalString(node, "fontName", path);
        if (fontName != null) {
            element.setFontName(fontName);
        }
        Integer fontStyle = ElementSupport.optionalInt(node, "fontStyle", path);
        if (fontStyle != null) {
            element.setFontStyle(fontStyle);
        }
        Integer fontSize = ElementSupport.optionalInt(node, "fontSize", path);
        if (fontSize != null) {
            element.setFontSize(fontSize);
        }
        TextAlign textAlign = ElementSupport.optionalEnum(TextAlign.class, node, "textAlign", path);
        if (textAlign != null) {
            element.setTextAlign(textAlign);
        }
        BaseLine baseLine = ElementSupport.optionalEnum(BaseLine.class, node, "baseLine", path);
        if (baseLine != null) {
            element.setBaseLine(baseLine);
        }
        Integer maxTextWidth = ElementSupport.optionalInt(node, "maxTextWidth", path);
        if (maxTextWidth != null) {
            element.setMaxTextWidth(maxTextWidth);
        }
        Integer lineHeight = ElementSupport.optionalInt(node, "lineHeight", path);
        if (lineHeight != null) {
            element.setLineHeight(lineHeight);
        }
        Integer maxLines = ElementSupport.optionalInt(node, "maxLines", path);
        if (maxLines != null) {
            element.setMaxLines(maxLines);
        }
        TextOverflow textOverflow = ElementSupport.optionalEnum(TextOverflow.class, node, "textOverflow", path);
        if (textOverflow != null) {
            element.setTextOverflow(textOverflow);
        }
        Integer letterSpacing = ElementSupport.optionalInt(node, "letterSpacing", path);
        if (letterSpacing != null) {
            element.setLetterSpacing(letterSpacing);
        }
        Boolean underline = ElementSupport.optionalBoolean(node, "underline", path);
        if (underline != null) {
            element.setUnderline(underline);
        }
        Boolean strikeThrough = ElementSupport.optionalBoolean(node, "strikeThrough", path);
        if (strikeThrough != null) {
            element.setStrikeThrough(strikeThrough);
        }
        WritingMode writingMode = ElementSupport.optionalEnum(WritingMode.class, node, "writingMode", path);
        if (writingMode != null) {
            blockStyle.setWritingMode(writingMode);
        }
        ColumnDirection columnDirection = ElementSupport.optionalEnum(
                ColumnDirection.class, node, "columnDirection", path);
        if (columnDirection != null) {
            blockStyle.setColumnDirection(columnDirection);
        }
        Integer maxVerticalWidth = ElementSupport.optionalInt(node, "maxVerticalWidth", path);
        if (maxVerticalWidth != null) {
            element.maxVerticalWidth(maxVerticalWidth);
        }
        VerticalAlign verticalAlign = ElementSupport.optionalEnum(VerticalAlign.class, node, "verticalAlign", path);
        if (verticalAlign != null) {
            element.setVerticalAlign(verticalAlign);
        }
        Integer columnSpacing = ElementSupport.optionalInt(node, "columnSpacing", path);
        if (columnSpacing != null) {
            element.setColumnSpacing(columnSpacing);
        }
        Map<String, Object> autoFit = ElementSupport.optionalMap(node, "autoFit", path);
        if (autoFit != null) {
            String autoFitPath = path + ".autoFit";
            ElementSupport.checkMapKeys(autoFit, autoFitPath, context, "targetWidth", "minFontSize");
            Object targetWidth = autoFit.get("targetWidth");
            Object minFontSize = autoFit.get("minFontSize");
            if (!(targetWidth instanceof Number) || !(minFontSize instanceof Number)) {
                throw new TemplateException(autoFitPath,
                        "targetWidth and minFontSize are required and must be numbers");
            }
            element.setAutoFitText(((Number) targetWidth).intValue(), ((Number) minFontSize).intValue());
        }
    }
}
