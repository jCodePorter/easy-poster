package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.exception.TemplateException;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 模板解析器功能测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class TemplateParserTest {

    private final TemplateParser parser = new TemplateParser();

    @Test
    public void testParseMinimalTemplate() {
        PosterTemplate template = parser.parse("{\"version\":1,\"width\":750,\"height\":1334,\"elements\":[]}");

        assertEquals(1, template.getVersion());
        assertEquals(Integer.valueOf(750), template.getWidth());
        assertEquals(Integer.valueOf(1334), template.getHeight());
        assertTrue(template.getElements().isEmpty());
    }

    @Test
    public void testVersionDefaultsToOne() {
        PosterTemplate template = parser.parse("{\"width\":100,\"height\":200}");

        assertEquals(1, template.getVersion());
        assertNotNull(template.getElements());
    }

    @Test
    public void testParseFromInputStream() {
        byte[] json = "{\"width\":100,\"height\":200}".getBytes(StandardCharsets.UTF_8);
        PosterTemplate template = parser.parse(new ByteArrayInputStream(json));

        assertEquals(Integer.valueOf(100), template.getWidth());
    }

    @Test
    public void testUnsupportedVersion() {
        assertTemplateException("{\"version\":2,\"width\":100,\"height\":200}", "version");
    }

    @Test
    public void testMissingWidth() {
        assertTemplateException("{\"height\":200}", "width");
    }

    @Test
    public void testNonPositiveHeight() {
        assertTemplateException("{\"width\":100,\"height\":0}", "height");
    }

    @Test
    public void testInvalidJson() {
        assertTemplateException("{invalid", "template");
    }

    @Test
    public void testUnknownTopLevelField() {
        assertTemplateException("{\"width\":100,\"height\":200,\"unknown\":1}", "unknown");
    }

    @Test
    public void testElementsAreParsed() {
        String json = "{\"width\":100,\"height\":200,\"elements\":["
                + "{\"type\":\"text\",\"id\":\"title\",\"text\":\"hi\",\"fontSize\":48,"
                + "\"position\":\"CENTER\",\"alpha\":0.5,\"rotate\":15,\"color\":\"#333333\","
                + "\"gradient\":{\"colors\":[\"#FF0000\",\"#00FF00\"],\"direction\":\"LEFT_RIGHT\"},"
                + "\"shadow\":{\"color\":\"#A0000000\",\"offsetX\":2,\"offsetY\":3,\"blurRadius\":4}}"
                + "]}";
        PosterTemplate template = parser.parse(json);

        ElementNode element = template.getElements().get(0);
        assertEquals("text", element.getType());
        assertEquals("title", element.getId());
        assertEquals(Integer.valueOf(48), element.getProperties().get("fontSize"));
        assertEquals(Float.valueOf(0.5f), element.getAlpha());
        assertEquals(Integer.valueOf(15), element.getRotate());
        assertNotNull(element.getPosition());
        assertTrue(element.getPosition().isTextual());
        assertEquals("LEFT_RIGHT", element.getGradient().getDirection());
        assertEquals(Integer.valueOf(4), element.getShadow().getBlurRadius());
    }

    @Test
    public void testMissingElementType() {
        assertTemplateException("{\"width\":100,\"height\":200,\"elements\":[{\"text\":\"hi\"}]}",
                "elements[0].type");
    }

    @Test
    public void testAlphaOutOfRange() {
        assertTemplateException("{\"width\":100,\"height\":200,\"elements\":["
                + "{\"type\":\"text\",\"alpha\":1.5}]}", "elements[0].alpha");
    }

    @Test
    public void testInvalidElementColor() {
        assertTemplateException("{\"width\":100,\"height\":200,\"elements\":["
                + "{\"type\":\"text\",\"color\":\"red\"}]}", "elements[0].color");
    }

    @Test
    public void testInvalidPositionAnchor() {
        assertTemplateException("{\"width\":100,\"height\":200,\"elements\":["
                + "{\"type\":\"text\",\"position\":\"TOP_MIDDLE\"}]}", "elements[0].position");
    }

    @Test
    public void testSolidBackgroundRequiresColor() {
        assertTemplateException("{\"width\":100,\"height\":200,\"background\":{\"type\":\"solid\"}}",
                "background.color");
    }

    @Test
    public void testImageBackgroundRequiresSrc() {
        assertTemplateException("{\"width\":100,\"height\":200,\"background\":{\"type\":\"image\"}}",
                "background.src");
    }

    @Test
    public void testGradientBackgroundValidation() {
        assertTemplateException("{\"width\":100,\"height\":200,\"background\":"
                + "{\"type\":\"gradient\",\"colors\":[\"#FF0000\"],\"direction\":\"LEFT_RIGHT\"}}",
                "background.colors");

        PosterTemplate template = parser.parse("{\"width\":100,\"height\":200,\"background\":"
                + "{\"type\":\"gradient\",\"colors\":[\"#FF0000\",\"#00FF00\"],"
                + "\"direction\":\"left_right\",\"gradientType\":\"radial\"}}");
        assertEquals("radial", template.getBackground().getGradientType());
    }

    @Test
    public void testUnsupportedBackgroundType() {
        assertTemplateException("{\"width\":100,\"height\":200,\"background\":{\"type\":\"video\"}}",
                "background.type");
    }

    @Test
    public void testEmptyJson() {
        assertTemplateException("  ", "template");
    }

    private void assertTemplateException(String json, String expectedPath) {
        try {
            parser.parse(json);
            fail("expected TemplateException");
        } catch (TemplateException e) {
            assertEquals(expectedPath, e.getPath());
            assertTrue(e.getMessage().startsWith(expectedPath));
        }
    }
}
