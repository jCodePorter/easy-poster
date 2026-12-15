package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.options.Background;
import com.bytefuture.easy.poster.options.Backgrounds;
import com.bytefuture.easy.poster.options.Fit;
import com.bytefuture.easy.poster.options.PosterOptions;
import com.bytefuture.easy.poster.template.codec.DecodeContext;
import com.bytefuture.easy.poster.template.codec.ElementRegistry;
import com.bytefuture.easy.poster.template.codec.ElementSupport;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 模板渲染器
 *
 * @author biaoy
 * @since 0.3.0
 */
public final class TemplateRenderer {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private TemplateRenderer() {
    }

    /**
     * 使用默认选项将模板与数据渲染为画布
     *
     * @param template 海报模板
     * @param data     数据源，可为 null
     * @return 画布
     */
    public static EasyPoster toPoster(PosterTemplate template, Map<String, Object> data) {
        return toPoster(template, data, TemplateRenderOptions.defaults());
    }

    /**
     * 将模板与数据渲染为画布
     *
     * @param template 海报模板
     * @param data     数据源，可为 null
     * @param options  模板渲染选项
     * @return 画布
     */
    public static EasyPoster toPoster(PosterTemplate template, Map<String, Object> data,
                                      TemplateRenderOptions options) {
        if (template == null) {
            throw new TemplateException("template", "template can not be null");
        }
        TemplateRenderOptions renderOptions = options == null ? TemplateRenderOptions.defaults() : options;
        PosterTemplate bound = bind(template, data, renderOptions);

        PosterOptions posterOptions = PosterOptions.builder()
                .size(bound.getWidth(), bound.getHeight())
                .background(toBackground(bound.getBackground()))
                .build();

        EasyPoster poster = new EasyPoster(posterOptions);
        ElementRegistry registry = ElementRegistry.defaults();
        List<ElementNode> elements = bound.getElements();
        for (int i = 0; i < elements.size(); i++) {
            DecodeContext context = new DecodeContext(posterOptions, renderOptions, registry,
                    "elements[" + i + "]");
            poster.addElement(registry.decode(elements.get(i), context));
        }
        return poster;
    }

    /**
     * 使用默认选项将模板渲染为图片
     *
     * @param template 海报模板
     * @param data     数据源，可为 null
     * @return 渲染结果
     */
    public static BufferedImage render(PosterTemplate template, Map<String, Object> data) {
        return toPoster(template, data).asImage();
    }

    /**
     * 将模板渲染为图片
     *
     * @param template 海报模板
     * @param data     数据源，可为 null
     * @param options  模板渲染选项
     * @return 渲染结果
     */
    public static BufferedImage render(PosterTemplate template, Map<String, Object> data,
                                       TemplateRenderOptions options) {
        return toPoster(template, data, options).asImage();
    }

    private static PosterTemplate bind(PosterTemplate template, Map<String, Object> data,
                                       TemplateRenderOptions options) {
        JsonNode root = OBJECT_MAPPER.valueToTree(template);
        JsonNode bound = new JsonBinder().bind(root, data, options.getMissingValuePolicy());
        return new TemplateParser().parse(bound);
    }

    private static Background toBackground(BackgroundNode node) {
        if (node == null) {
            return Backgrounds.white();
        }
        String type = node.getType() == null ? "" : node.getType().trim().toLowerCase(Locale.ROOT);
        switch (type) {
            case "solid":
                return Backgrounds.solid(ColorParser.parse(node.getColor(), "background.color"));
            case "transparent":
                return Backgrounds.transparent();
            case "image":
                Fit fit = node.getFit() == null
                        ? Fit.COVER
                        : ElementSupport.parseEnum(Fit.class, node.getFit(), "background.fit");
                return Backgrounds.image(node.getSrc(), fit);
            case "gradient":
                Gradient gradient = ElementSupport.buildGradient(node.getColors(), node.getDirection(),
                        node.getGradientType(), node.getFractions(), "background");
                return Backgrounds.gradient(gradient);
            default:
                throw new TemplateException("background.type", "unsupported background type: " + node.getType());
        }
    }
}
