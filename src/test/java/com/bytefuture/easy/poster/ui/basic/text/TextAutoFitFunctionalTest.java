package com.bytefuture.easy.poster.ui.basic.text;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.style.TextOverflow;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import org.junit.Test;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 多行自适应字号功能测试与 UI 输出测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextAutoFitFunctionalTest {

    @Test
    public void testAutoFitInsideBoxAndStableRepeatRender() {
        EasyPoster poster = new EasyPoster(420, 280);
        TextElement element = poster.addTextElement("三行文本自动缩放\n填满文本框内容")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 72))
                .setFontSize(72)
                .setLineHeight(64)
                .setTextAlign(com.bytefuture.easy.poster.model.TextAlign.CENTER)
                .setVerticalAlign(com.bytefuture.easy.poster.model.VerticalAlign.CENTER)
                .setAutoFitText(300, 160, 12)
                .setPosition(AbsolutePosition.of(Point.of(60, 60)));

        BufferedImage first = poster.asImage();
        BufferedImage second = poster.asImage();

        assertArrayEquals(pixels(first), pixels(second));
        assertEquals(Integer.valueOf(72), element.getBlockStyle().getFontSize());
        int[] bounds = darkBounds(first, 0, 0, first.getWidth(), first.getHeight());
        assertTrue("auto fit text should render", bounds != null);
        assertTrue(bounds[0] >= 59);
        assertTrue(bounds[2] <= 361);
        assertTrue(bounds[1] >= 59);
        assertTrue(bounds[3] <= 221);
        assertTrue("text should occupy a reasonable part of target height", bounds[3] - bounds[1] >= 60);

        writeOutput(poster, "output/text/text_autofit.png");
    }

    @Test
    public void testDifferentTextLengthsChooseDifferentFontSizes() {
        EasyPoster poster = new EasyPoster(520, 200);
        poster.addTextElement("短句")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 64))
                .setFontSize(64)
                .setLineHeight(60)
                .setAutoFitText(220, 60, 10)
                .setPosition(AbsolutePosition.of(Point.of(20, 40)));
        poster.addTextElement("这是一段明显更长的文本内容用于对比字号")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 64))
                .setFontSize(64)
                .setLineHeight(60)
                .setAutoFitText(220, 60, 10)
                .setPosition(AbsolutePosition.of(Point.of(280, 40)));

        BufferedImage image = poster.asImage();
        int[] shortBounds = darkBounds(image, 20, 40, 240, 160);
        int[] longBounds = darkBounds(image, 280, 40, 500, 160);
        assertTrue(shortBounds != null);
        assertTrue(longBounds != null);
        assertTrue("short text should use larger glyphs than long text",
                (shortBounds[3] - shortBounds[1]) > (longBounds[3] - longBounds[1]));
    }

    @Test
    public void testMinFontFallbackWithEllipsis() {
        EasyPoster poster = new EasyPoster(380, 220);
        poster.addTextElement("最小字号仍然超出目标框时的长文本用于验证省略效果")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 32))
                .setFontSize(32)
                .setLineHeight(30)
                .setAutoFitText(220, 70, 32)
                .setTextOverflow(TextOverflow.ELLIPSIS)
                .setPosition(AbsolutePosition.of(Point.of(40, 40)));

        BufferedImage image = poster.asImage();
        int[] bounds = darkBounds(image, 0, 0, image.getWidth(), image.getHeight());
        assertTrue(bounds != null);
        assertTrue(bounds[0] >= 40 - 1);
        assertTrue(bounds[2] <= 260 + 1);
        assertTrue(bounds[1] >= 40 - 1);
        assertTrue(bounds[3] <= 110 + 1);

        writeOutput(poster, "output/text/text_autofit_fallback.png");
    }

    private int[] pixels(BufferedImage image) {
        int[] data = new int[image.getWidth() * image.getHeight()];
        image.getRGB(0, 0, image.getWidth(), image.getHeight(), data, 0, image.getWidth());
        return data;
    }

    private int[] darkBounds(BufferedImage image, int x1, int y1, int x2, int y2) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = -1;
        int maxY = -1;
        for (int y = y1; y < y2; y++) {
            for (int x = x1; x < x2; x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                if (r < 100 && g < 100 && b < 100) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < 0) {
            return null;
        }
        return new int[]{minX, minY, maxX, maxY};
    }

    private void writeOutput(EasyPoster poster, String path) {
        new File("output/text").mkdirs();
        File file = new File(path);
        poster.asFile("png", file.getPath());
        assertTrue(file.exists());
        assertTrue(file.length() > 0);
    }
}
