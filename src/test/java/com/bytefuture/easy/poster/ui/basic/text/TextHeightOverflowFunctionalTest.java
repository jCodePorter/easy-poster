package com.bytefuture.easy.poster.ui.basic.text;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.text.style.TextOverflow;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import org.junit.Test;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

import static org.junit.Assert.assertTrue;

/**
 * 高度溢出截断与裁剪功能测试及 UI 输出测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextHeightOverflowFunctionalTest {

    @Test
    public void testEllipsisAndClipBoxes() {
        EasyPoster poster = new EasyPoster(520, 220);
        poster.addTextElement("第一行内容\n第二行内容\n第三行内容\n第四行内容")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 22))
                .setFontSize(22)
                .setLineHeight(30)
                .setWidth(200)
                .setHeight(60)
                .setTextOverflow(TextOverflow.ELLIPSIS)
                .setPosition(AbsolutePosition.of(Point.of(40, 50)));
        poster.addTextElement("第一行内容\n第二行内容\n第三行内容\n第四行内容")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 22))
                .setFontSize(22)
                .setLineHeight(30)
                .setWidth(200)
                .setHeight(60)
                .setTextOverflow(TextOverflow.CLIP)
                .setPosition(AbsolutePosition.of(Point.of(280, 50)));

        BufferedImage image = poster.asImage();
        assertTrue(darkBounds(image, 40, 50, 240, 110) != null);
        assertTrue(darkBounds(image, 280, 50, 480, 110) != null);
        assertTrue("no text below ellipsis box", darkBounds(image, 40, 111, 240, 220) == null);
        assertTrue("no text below clip box", darkBounds(image, 280, 111, 480, 220) == null);

        writeOutput(poster, "output/text/text_height_overflow.png");
    }

    @Test
    public void testHeightSmallerThanLineHeightPixelClip() {
        EasyPoster poster = new EasyPoster(260, 170);
        poster.addTextElement("半行裁剪")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 28))
                .setFontSize(28)
                .setLineHeight(40)
                .setWidth(180)
                .setHeight(20)
                .setPosition(AbsolutePosition.of(Point.of(40, 50)));

        BufferedImage image = poster.asImage();
        assertTrue("visible part should render", darkBounds(image, 40, 50, 220, 70) != null);
        assertTrue("clipped area should be blank", darkBounds(image, 40, 71, 220, 150) == null);
    }

    private int[] darkBounds(BufferedImage image, int x1, int y1, int x2, int y2) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = -1;
        int maxY = -1;
        for (int y = Math.max(0, y1); y < Math.min(image.getHeight(), y2); y++) {
            for (int x = Math.max(0, x1); x < Math.min(image.getWidth(), x2); x++) {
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
