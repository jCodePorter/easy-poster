package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.geometry.Position;
import com.bytefuture.easy.poster.model.GradientDirection;
import com.bytefuture.easy.poster.model.GradientType;
import com.bytefuture.easy.poster.options.Fit;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 海报模板解析器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class TemplateParser {

    /**
     * 当前支持的模板版本
     */
    private static final int SUPPORTED_VERSION = 1;

    private final ObjectMapper objectMapper;

    /**
     * 构造模板解析器
     */
    public TemplateParser() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_TRAILING_TOKENS, true);
    }

    /**
     * 解析模板 JSON 字符串
     *
     * @param json 模板 JSON
     * @return 海报模板
     */
    public PosterTemplate parse(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new TemplateException("template", "template json can not be empty");
        }
        try {
            return parseTree(objectMapper.readTree(json));
        } catch (JsonProcessingException e) {
            throw new TemplateException(jsonPath(e), "invalid template json: " + e.getOriginalMessage(), e);
        }
    }

    /**
     * 解析模板 JSON 输入流
     *
     * @param inputStream 模板 JSON 输入流
     * @return 海报模板
     */
    public PosterTemplate parse(InputStream inputStream) {
        if (inputStream == null) {
            throw new TemplateException("template", "template input stream can not be null");
        }
        try {
            return parseTree(objectMapper.readTree(inputStream));
        } catch (JsonProcessingException e) {
            throw new TemplateException(jsonPath(e), "invalid template json: " + e.getOriginalMessage(), e);
        } catch (IOException e) {
            throw new TemplateException("template", "failed to read template json", e);
        }
    }

    /**
     * 解析模板 JSON 树
     *
     * @param root 模板 JSON 树
     * @return 海报模板
     */
    public PosterTemplate parse(JsonNode root) {
        try {
            return parseTree(root);
        } catch (JsonProcessingException e) {
            throw new TemplateException(jsonPath(e), "invalid template json: " + e.getOriginalMessage(), e);
        }
    }

    private PosterTemplate parseTree(JsonNode root) throws JsonProcessingException {
        if (root == null || root.isNull()) {
            throw new TemplateException("template", "template json can not be empty");
        }
        if (!root.isObject()) {
            throw new TemplateException("template", "template json must be an object");
        }
        PosterTemplate template = objectMapper.treeToValue(root, PosterTemplate.class);
        validate(template);
        return template;
    }

    private void validate(PosterTemplate template) {
        if (template.getVersion() != SUPPORTED_VERSION) {
            throw new TemplateException("version", "unsupported template version: " + template.getVersion());
        }
        if (template.getWidth() == null || template.getWidth() <= 0) {
            throw new TemplateException("width", "width must be greater than 0");
        }
        if (template.getHeight() == null || template.getHeight() <= 0) {
            throw new TemplateException("height", "height must be greater than 0");
        }
        validateBackground(template.getBackground());
        if (template.getElements() == null) {
            template.setElements(new ArrayList<>());
        }
        List<ElementNode> elements = template.getElements();
        for (int i = 0; i < elements.size(); i++) {
            validateElement(elements.get(i), "elements[" + i + "]");
        }
    }

    private void validateBackground(BackgroundNode background) {
        if (background == null) {
            return;
        }
        if (background.getType() == null || background.getType().trim().isEmpty()) {
            throw new TemplateException("background.type", "background type is required");
        }
        String type = background.getType().trim().toLowerCase(Locale.ROOT);
        switch (type) {
            case "solid":
                if (background.getColor() == null || background.getColor().trim().isEmpty()) {
                    throw new TemplateException("background.color", "solid background requires color");
                }
                ColorParser.parse(background.getColor(), "background.color");
                break;
            case "transparent":
                break;
            case "image":
                if (background.getSrc() == null || background.getSrc().trim().isEmpty()) {
                    throw new TemplateException("background.src", "image background requires src");
                }
                if (background.getFit() != null) {
                    parseEnum(Fit.class, background.getFit(), "background.fit");
                }
                break;
            case "gradient":
                validateGradient(background.getColors(), background.getDirection(),
                        background.getGradientType(), background.getFractions(), "background");
                break;
            default:
                throw new TemplateException("background.type", "unsupported background type: " + background.getType());
        }
    }

    private void validateElement(ElementNode element, String path) {
        if (element == null) {
            throw new TemplateException(path, "element can not be null");
        }
        if (element.getType() == null || element.getType().trim().isEmpty()) {
            throw new TemplateException(path + ".type", "element type is required");
        }
        if (element.getAlpha() != null && (element.getAlpha() < 0 || element.getAlpha() > 1)) {
            throw new TemplateException(path + ".alpha", "alpha must be between 0 and 1");
        }
        if (element.getColor() != null) {
            ColorParser.parse(element.getColor(), path + ".color");
        }
        if (element.getGradient() != null) {
            GradientNode gradient = element.getGradient();
            validateGradient(gradient.getColors(), gradient.getDirection(), gradient.getType(),
                    gradient.getFractions(), path + ".gradient");
        }
        if (element.getShadow() != null) {
            ShadowNode shadow = element.getShadow();
            if (shadow.getColor() == null || shadow.getColor().trim().isEmpty()) {
                throw new TemplateException(path + ".shadow.color", "shadow color is required");
            }
            ColorParser.parse(shadow.getColor(), path + ".shadow.color");
        }
        if (element.getPosition() != null && !element.getPosition().isNull()) {
            Position position = PositionParser.parse(element.getPosition(), path + ".position");
            if (position == null) {
                throw new TemplateException(path + ".position", "invalid position");
            }
        }
    }

    private void validateGradient(String[] colors, String direction, String type, float[] fractions, String path) {
        if (colors == null || colors.length < 2) {
            throw new TemplateException(path + ".colors", "gradient requires at least 2 colors");
        }
        for (int i = 0; i < colors.length; i++) {
            ColorParser.parse(colors[i], path + ".colors[" + i + "]");
        }
        if (direction == null || direction.trim().isEmpty()) {
            throw new TemplateException(path + ".direction", "gradient direction is required");
        }
        parseEnum(GradientDirection.class, direction, path + ".direction");
        if (type != null) {
            parseEnum(GradientType.class, type, path + ".type");
        }
        if (fractions != null && fractions.length != colors.length) {
            throw new TemplateException(path + ".fractions", "fractions length must equal colors length");
        }
    }

    private <E extends Enum<E>> E parseEnum(Class<E> enumType, String value, String path) {
        if (value == null || value.trim().isEmpty()) {
            throw new TemplateException(path, "value can not be empty");
        }
        String normalized = value.trim().replace("_", "").toLowerCase(Locale.ROOT);
        for (E constant : enumType.getEnumConstants()) {
            if (constant.name().replace("_", "").toLowerCase(Locale.ROOT).equals(normalized)) {
                return constant;
            }
        }
        throw new TemplateException(path, "unsupported value: " + value);
    }

    private String jsonPath(JsonProcessingException e) {
        if (!(e instanceof JsonMappingException)) {
            return "template";
        }
        StringBuilder path = new StringBuilder();
        for (JsonMappingException.Reference reference : ((JsonMappingException) e).getPath()) {
            if (reference.getFieldName() != null) {
                if (path.length() > 0) {
                    path.append('.');
                }
                path.append(reference.getFieldName());
            } else if (reference.getIndex() >= 0) {
                path.append('[').append(reference.getIndex()).append(']');
            }
        }
        return path.length() == 0 ? "template" : path.toString();
    }
}
