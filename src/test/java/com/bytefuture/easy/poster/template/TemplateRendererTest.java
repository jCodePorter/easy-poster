package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import org.junit.Test;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 模板渲染功能测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class TemplateRendererTest {

    private final TemplateParser parser = new TemplateParser();

    @Test
    public void testRenderSolidBackground() {
        PosterTemplate template = parser.parse("{\"width\":100,\"height\":100,"
                + "\"background\":{\"type\":\"solid\",\"color\":\"#FF0000\"},\"elements\":[]}");

        BufferedImage image = TemplateRenderer.render(template, null);

        assertEquals(100, image.getWidth());
        assertEquals(100, image.getHeight());
        assertEquals(0xFFFF0000, image.getRGB(0, 0));
    }

    @Test
    public void testRenderGradientBackground() {
        PosterTemplate template = parser.parse("{\"width\":100,\"height\":100,"
                + "\"background\":{\"type\":\"gradient\",\"colors\":[\"#FF0000\",\"#0000FF\"],"
                + "\"direction\":\"TOP_BOTTOM\"},\"elements\":[]}");

        BufferedImage image = TemplateRenderer.render(template, null);
        int top = image.getRGB(50, 0);
        int bottom = image.getRGB(50, 99);

        assertTrue(red(top) > blue(top));
        assertTrue(blue(bottom) > red(bottom));
    }

    @Test
    public void testRenderTransparentBackground() {
        PosterTemplate template = parser.parse("{\"width\":50,\"height\":50,"
                + "\"background\":{\"type\":\"transparent\"},\"elements\":[]}");

        BufferedImage image = TemplateRenderer.render(template, null);

        assertEquals(0, image.getRGB(0, 0) >>> 24);
    }

    @Test
    public void testDataBinding() {
        PosterTemplate template = parser.parse("{\"width\":200,\"height\":100,\"elements\":["
                + "{\"type\":\"text\",\"text\":\"欢迎 ${name}\"}]}");
        Map<String, Object> data = new HashMap<>();
        data.put("name", "小明");

        EasyPoster poster = TemplateRenderer.toPoster(template, data);
        TextElement text = (TextElement) poster.getElements().get(0);

        assertEquals("欢迎 小明", text.getTextSpans().get(0).getText());
    }

    @Test
    public void testMissingDataStrict() {
        PosterTemplate template = parser.parse("{\"width\":200,\"height\":100,\"elements\":["
                + "{\"type\":\"text\",\"text\":\"${name}\"}]}");

        try {
            TemplateRenderer.toPoster(template, null);
            fail("expected TemplateException");
        } catch (TemplateException e) {
            assertEquals("elements[0].text", e.getPath());
        }
    }

    @Test
    public void testMissingDataEmpty() {
        PosterTemplate template = parser.parse("{\"width\":200,\"height\":100,\"elements\":["
                + "{\"type\":\"text\",\"text\":\"你好 ${name}\"}]}");

        EasyPoster poster = TemplateRenderer.toPoster(template, null,
                TemplateRenderOptions.builder().missingValuePolicy(MissingValuePolicy.EMPTY).build());
        TextElement text = (TextElement) poster.getElements().get(0);

        assertEquals("你好 ", text.getTextSpans().get(0).getText());
    }

    @Test
    public void testUnknownElementType() {
        PosterTemplate template = parser.parse("{\"width\":200,\"height\":100,\"elements\":["
                + "{\"type\":\"video\"}]}");

        try {
            TemplateRenderer.toPoster(template, null);
            fail("expected TemplateException");
        } catch (TemplateException e) {
            assertEquals("elements[0].type", e.getPath());
        }
    }

    @Test
    public void testLooseStrictKeys() {
        PosterTemplate template = parser.parse("{\"width\":200,\"height\":100,\"elements\":["
                + "{\"type\":\"text\",\"text\":\"hi\",\"bogus\":1}]}");

        EasyPoster poster = TemplateRenderer.toPoster(template, null,
                TemplateRenderOptions.builder().strictKeys(false).build());

        assertEquals(1, poster.getElements().size());
    }

    @Test
    public void testNestedComposeElement() {
        PosterTemplate template = parser.parse("{\"width\":200,\"height\":100,\"elements\":["
                + "{\"type\":\"compose\",\"base\":{\"type\":\"text\",\"text\":\"hi\"}}]}");

        EasyPoster poster = TemplateRenderer.toPoster(template, null);

        assertEquals(1, poster.getElements().size());
        assertTrue(poster.getElements().get(0) instanceof com.bytefuture.easy.poster.element.advance.ComposeElement);
    }

    private int red(int rgb) {
        return (rgb >> 16) & 0xFF;
    }

    private int blue(int rgb) {
        return rgb & 0xFF;
    }
}
