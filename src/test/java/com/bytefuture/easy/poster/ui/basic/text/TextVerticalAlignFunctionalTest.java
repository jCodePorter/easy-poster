package com.bytefuture.easy.poster.ui.basic.text;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.advance.FlexContainer;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Direction;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.RelativePosition;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.JustifyContent;
import com.bytefuture.easy.poster.model.VerticalAlign;
import org.junit.Test;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

import static org.junit.Assert.assertTrue;

/**
 * 文本框垂直对齐功能测试与 UI 输出测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextVerticalAlignFunctionalTest {

    @Test
    public void testVerticalAlignPixelsAndOutput() {
        EasyPoster poster = new EasyPoster(360, 440);
        String text = "对齐";
        int[] tops = {20, 170, 320};
        VerticalAlign[] aligns = {VerticalAlign.TOP, VerticalAlign.CENTER, VerticalAlign.BOTTOM};
        for (int i = 0; i < aligns.length; i++) {
            poster.addTextElement(text)
                    .setFont(new Font(Font.DIALOG, Font.BOLD, 32))
                    .setFontSize(32)
                    .setLineHeight(60)
                    .setWidth(240)
                    .setHeight(100)
                    .setVerticalAlign(aligns[i])
                    .setTextAlign(com.bytefuture.easy.poster.model.TextAlign.CENTER)
                    .setPosition(AbsolutePosition.of(Point.of(60, tops[i])));
        }

        BufferedImage image = poster.asImage();
        int[] minYs = new int[3];
        int[] maxYs = new int[3];
        for (int i = 0; i < 3; i++) {
            int[] bounds = darkBounds(image, 60, tops[i], 300, tops[i] + 100);
            assertTrue("text should be rendered in box " + i, bounds != null);
            minYs[i] = bounds[1];
            maxYs[i] = bounds[3];
            assertTrue(bounds[1] >= tops[i] - 1);
            assertTrue(bounds[3] <= tops[i] + 100 + 1);
        }
        assertTrue("TOP should be above CENTER", minYs[0] < minYs[1]);
        assertTrue("CENTER should be above BOTTOM", minYs[1] < minYs[2]);
        assertTrue("vertical offsets should be distinguishable", minYs[2] - minYs[0] >= 50);

        writeOutput(poster, "output/text/text_vertical_align.png");
    }

    @Test
    public void testCenterPositionUsesBoxDimensions() {
        EasyPoster poster = new EasyPoster(400, 300);
        poster.addTextElement("居中")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 24))
                .setFontSize(24)
                .setLineHeight(50)
                .setWidth(200)
                .setHeight(100)
                .setTextAlign(com.bytefuture.easy.poster.model.TextAlign.CENTER)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setPosition(RelativePosition.of(Direction.CENTER));

        BufferedImage image = poster.asImage();
        int[] bounds = darkBounds(image, 0, 0, image.getWidth(), image.getHeight());
        assertTrue(bounds != null);
        assertTrue("box left", bounds[0] >= 100);
        assertTrue("box top", bounds[1] >= 100);
        assertTrue("box right", bounds[2] <= 300);
        assertTrue("box bottom", bounds[3] <= 200);
        int centerX = (bounds[0] + bounds[2]) / 2;
        assertTrue(Math.abs(centerX - 200) <= 12);
    }

    @Test
    public void testFlexContainerUsesTextBoxMeasurement() {
        EasyPoster poster = new EasyPoster(320, 180);
        FlexContainer flex = FlexContainer.of(300, 160)
                .setPadding(com.bytefuture.easy.poster.geometry.Margin.of(0))
                .setDirection(com.bytefuture.easy.poster.model.FlexDirection.ROW)
                .setJustifyContent(JustifyContent.SPACE_BETWEEN)
                .setColor(Color.decode("#EEF4FF"))
                .setPosition(AbsolutePosition.of(Point.of(10, 10)));
        flex.addChild(new TextElement("框")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 24))
                .setFontSize(24)
                .setLineHeight(40)
                .setWidth(140)
                .setHeight(70)
                .setTextAlign(com.bytefuture.easy.poster.model.TextAlign.CENTER)
                .setVerticalAlign(VerticalAlign.CENTER));
        flex.addChild(new com.bytefuture.easy.poster.element.basic.RectangleElement(40, 30)
                .setColor(Color.decode("#CCCCCC")));
        poster.addElement(flex);

        BufferedImage image = poster.asImage();
        int[] bounds = darkBounds(image, 10, 10, 310, 170);
        assertTrue(bounds != null);
        // 文本框测量尺寸 140x70，X 居中于框宽后字形应位于约 x=68，高度居中后字形顶部约 y=28
        assertTrue("bounds=" + bounds[0] + "," + bounds[1], bounds[0] >= 55 && bounds[0] <= 85);
        assertTrue("bounds=" + bounds[2] + "," + bounds[3], bounds[2] <= 150);
        assertTrue("bounds=" + bounds[0] + "," + bounds[1], bounds[1] >= 24 && bounds[1] <= 45);
        assertTrue("bounds=" + bounds[2] + "," + bounds[3], bounds[3] <= 80);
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
