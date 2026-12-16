package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.advance.ComposeElement;
import com.bytefuture.easy.poster.element.advance.RepeatElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderer;
import org.junit.Test;

import java.awt.image.BufferedImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 组合与平铺元素编解码功能测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class ComposeRepeatCodecTest {

    private final TemplateParser parser = new TemplateParser();

    @Test
    public void testDecodeCompose() {
        Object element = decode("{\"type\":\"compose\","
                + "\"base\":{\"type\":\"text\",\"text\":\"标题\",\"position\":\"CENTER\"},"
                + "\"children\":["
                + "{\"direction\":\"BOTTOM\",\"strict\":true,\"element\":"
                + "{\"type\":\"text\",\"text\":\"副标题\",\"position\":{\"mode\":\"relative\","
                + "\"anchor\":\"TOP_CENTER\",\"margin\":{\"top\":8}}}},"
                + "{\"direction\":\"BOTTOM\",\"follow\":true,\"element\":{\"type\":\"text\",\"text\":\"说明\"}}"
                + "]}");

        assertTrue(element instanceof ComposeElement);
    }

    @Test
    public void testComposeMissingBase() {
        assertPath("{\"type\":\"compose\",\"children\":[]}", "elements[0].base");
    }

    @Test
    public void testComposeChildNotComposable() {
        assertPath("{\"type\":\"compose\",\"base\":{\"type\":\"text\",\"text\":\"hi\"},"
                + "\"children\":[{\"direction\":\"BOTTOM\",\"element\":{\"type\":\"repeat\","
                + "\"element\":{\"type\":\"text\",\"text\":\"x\"}}}]}",
                "elements[0].children[0].element.type");
    }

    @Test
    public void testComposeChildUnknownFieldStrict() {
        assertPath("{\"type\":\"compose\",\"base\":{\"type\":\"text\",\"text\":\"hi\"},"
                + "\"children\":[{\"direction\":\"BOTTOM\",\"element\":{\"type\":\"text\",\"text\":\"x\"},"
                + "\"bogus\":1}]}",
                "elements[0].children[0].bogus");
    }

    @Test
    public void testComposeChildMissingDirection() {
        assertPath("{\"type\":\"compose\",\"base\":{\"type\":\"text\",\"text\":\"hi\"},"
                + "\"children\":[{\"element\":{\"type\":\"text\",\"text\":\"x\"}}]}",
                "elements[0].children[0].direction");
    }

    @Test
    public void testDecodeRepeat() {
        Object element = decode("{\"type\":\"repeat\","
                + "\"element\":{\"type\":\"text\",\"text\":\"水印\",\"position\":\"CENTER\"},"
                + "\"xInterval\":20,\"yInterval\":10,"
                + "\"layout\":{\"rows\":2,\"cols\":3,\"margin\":{\"left\":10,\"top\":10}}}");

        assertTrue(element instanceof RepeatElement);
    }

    @Test
    public void testRepeatNotRepeatable() {
        assertPath("{\"type\":\"repeat\",\"element\":{\"type\":\"line\","
                + "\"start\":{\"x\":0,\"y\":0},\"end\":{\"x\":10,\"y\":10}}}",
                "elements[0].element.type");
    }

    @Test
    public void testRepeatLayoutMissingCols() {
        assertPath("{\"type\":\"repeat\",\"element\":{\"type\":\"text\",\"text\":\"x\"},"
                + "\"layout\":{\"rows\":2}}", "elements[0].layout.cols");
    }

    @Test
    public void testRenderRepeatCompose() {
        EasyPoster poster = toPoster("{\"type\":\"repeat\","
                + "\"element\":{\"type\":\"compose\","
                + "\"base\":{\"type\":\"text\",\"text\":\"水印\",\"position\":\"CENTER\"},"
                + "\"children\":[{\"direction\":\"BOTTOM\",\"element\":{\"type\":\"text\",\"text\":\"watermark\","
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"TOP_CENTER\",\"margin\":{\"top\":4}}}}]},"
                + "\"layout\":{\"rows\":2,\"cols\":2}}");

        BufferedImage image = poster.asImage();
        int colored = 0;
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                if ((image.getRGB(x, y) & 0xFFFFFF) != 0xFFFFFF) {
                    colored++;
                }
            }
        }
        assertTrue(colored > 50);
    }

    private Object decode(String elementJson) {
        return toPoster(elementJson).getElements().get(0);
    }

    private EasyPoster toPoster(String elementJson) {
        PosterTemplate template = parser.parse("{\"width\":400,\"height\":300,\"elements\":[" + elementJson + "]}");
        return TemplateRenderer.toPoster(template, null);
    }

    private void assertPath(String elementJson, String expectedPath) {
        try {
            toPoster(elementJson);
            fail("expected TemplateException");
        } catch (TemplateException e) {
            assertEquals(expectedPath, e.getPath());
        }
    }
}
