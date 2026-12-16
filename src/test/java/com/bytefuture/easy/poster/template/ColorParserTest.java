package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.exception.TemplateException;
import org.junit.Test;

import java.awt.Color;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

/**
 * 颜色解析功能测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class ColorParserTest {

    @Test
    public void testRgbColor() {
        Color color = ColorParser.parse("#4E7DF0", "color");

        assertEquals(0x4E, color.getRed());
        assertEquals(0x7D, color.getGreen());
        assertEquals(0xF0, color.getBlue());
        assertEquals(255, color.getAlpha());
    }

    @Test
    public void testArgbColor() {
        Color color = ColorParser.parse("#80FF0000", "color");

        assertEquals(0x80, color.getAlpha());
        assertEquals(255, color.getRed());
        assertEquals(0, color.getGreen());
        assertEquals(0, color.getBlue());
    }

    @Test
    public void testLowercaseColor() {
        Color color = ColorParser.parse("#ff0000", "color");

        assertEquals(255, color.getRed());
    }

    @Test
    public void testNullColor() {
        assertNull(ColorParser.parse(null, "color"));
    }

    @Test
    public void testMissingPrefix() {
        assertTemplateException("FF0000", "color", "#");
    }

    @Test
    public void testInvalidLength() {
        assertTemplateException("#FFF", "color", "#RRGGBB");
    }

    @Test
    public void testInvalidHex() {
        assertTemplateException("#GGGGGG", "color", "invalid color");
    }

    @Test
    public void testEmptyColor() {
        assertTemplateException("  ", "color", "empty");
    }

    private void assertTemplateException(String value, String path, String messagePart) {
        try {
            ColorParser.parse(value, path);
            fail("expected TemplateException");
        } catch (TemplateException e) {
            assertEquals(path, e.getPath());
            if (!e.getMessage().contains(messagePart)) {
                fail("unexpected message: " + e.getMessage());
            }
        }
    }
}
