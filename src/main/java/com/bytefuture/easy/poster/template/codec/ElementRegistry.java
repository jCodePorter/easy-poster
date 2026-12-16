package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.template.ElementNode;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 元素编解码器注册表
 *
 * @author biaoy
 * @since 0.3.0
 */
public class ElementRegistry {

    /**
     * 类型名称到编解码器的映射
     */
    private final Map<String, ElementCodec> codecs = new LinkedHashMap<>();

    /**
     * 创建包含全部内置元素的注册表
     *
     * @return 元素注册表
     */
    public static ElementRegistry defaults() {
        ElementRegistry registry = new ElementRegistry();
        registry.register(new TextCodec());
        registry.register(new ImageCodec());
        registry.register(new RectangleCodec());
        registry.register(new CircleCodec());
        registry.register(new LineCodec());
        registry.register(new QrCodeCodec());
        registry.register(new FivePointedStarCodec());
        registry.register(new RegularPolygonCodec());
        registry.register(new BarChartCodec());
        registry.register(new LineChartCodec());
        registry.register(new PieChartCodec());
        registry.register(new FunnelChartCodec());
        registry.register(new ComposeCodec());
        registry.register(new RepeatCodec());
        registry.register(new ContainerCodec());
        registry.register(new FlexCodec());
        registry.register(new GridCodec());
        return registry;
    }

    /**
     * 注册元素编解码器
     *
     * @param codec 元素编解码器
     * @return 当前注册表
     */
    public ElementRegistry register(ElementCodec codec) {
        if (codec == null || codec.type() == null) {
            throw new TemplateException("registry", "element codec and type can not be null");
        }
        codecs.put(normalize(codec.type()), codec);
        return this;
    }

    /**
     * 判断是否支持指定元素类型
     *
     * @param type 元素类型
     * @return 支持时返回 true
     */
    public boolean supports(String type) {
        return type != null && codecs.containsKey(normalize(type));
    }

    /**
     * 解码元素节点
     *
     * @param node    元素节点
     * @param context 解码上下文
     * @return 元素
     */
    public IElement decode(ElementNode node, DecodeContext context) {
        if (node == null || node.getType() == null || node.getType().trim().isEmpty()) {
            throw new TemplateException(context.getPath() + ".type", "element type is required");
        }
        ElementCodec codec = codecs.get(normalize(node.getType()));
        if (codec == null) {
            throw new TemplateException(context.getPath() + ".type",
                    "unsupported element type: " + node.getType());
        }
        return codec.decode(node, context);
    }

    private static String normalize(String type) {
        return type.trim().toLowerCase(Locale.ROOT);
    }
}
