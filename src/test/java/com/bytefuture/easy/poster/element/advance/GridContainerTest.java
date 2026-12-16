package com.bytefuture.easy.poster.element.advance;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.LocalAbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.ItemAlign;
import org.junit.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;

import static org.junit.Assert.assertEquals;

/**
 * Grid 容器功能测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class GridContainerTest {

    private RectangleElement rect(int width, int height, Color color) {
        RectangleElement rect = new RectangleElement(width, height);
        rect.setColor(color);
        return rect;
    }

    @Test
    public void testColumnsModeWithCenterAlignment() {
        EasyPoster poster = new EasyPoster(300, 300);
        GridContainer grid = GridContainer.of(210, 210)
                .setColumns(2)
                .setGap(10)
                .setHorizontalAlign(ItemAlign.CENTER)
                .setVerticalAlign(ItemAlign.CENTER)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)))
                .addChild(rect(40, 20, Color.RED))
                .addChild(rect(30, 20, Color.BLUE))
                .addChild(rect(50, 30, Color.GREEN));
        poster.addElement(grid);

        BufferedImage image = poster.asImage();
        // content 210x210 -> cell 100x100; first cell center at (10+30=40, 10+40=50)
        assertEquals(Color.RED.getRGB(), image.getRGB(55, 65));
        // second cell x=10+110+35=155, y=50
        assertEquals(Color.BLUE.getRGB(), image.getRGB(165, 65));
        // third cell row1 col0: x=40, y=10+110+35=155
        assertEquals(Color.GREEN.getRGB(), image.getRGB(55, 165));
    }

    @Test
    public void testFixedCellMode() {
        EasyPoster poster = new EasyPoster(300, 200);
        GridContainer grid = GridContainer.of(190, 100)
                .setCellWidth(50)
                .setCellHeight(40)
                .setGap(10)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)))
                .addChild(rect(20, 20, Color.RED))
                .addChild(rect(20, 20, Color.BLUE))
                .addChild(rect(20, 20, Color.GREEN))
                .addChild(rect(20, 20, Color.YELLOW));
        poster.addElement(grid);

        BufferedImage image = poster.asImage();
        assertEquals(Color.RED.getRGB(), image.getRGB(20, 20));
        assertEquals(Color.BLUE.getRGB(), image.getRGB(80, 20));
        assertEquals(Color.GREEN.getRGB(), image.getRGB(140, 20));
        assertEquals(Color.YELLOW.getRGB(), image.getRGB(20, 70));
    }

    @Test
    public void testOutOfFlowChildDoesNotOccupyCell() {
        EasyPoster poster = new EasyPoster(300, 300);
        RectangleElement overlay = rect(30, 30, Color.MAGENTA);
        overlay.setPosition(LocalAbsolutePosition.of(Point.of(120, 120)));
        GridContainer grid = GridContainer.of(200, 200)
                .setColumns(2)
                .addChild(rect(40, 20, Color.RED))
                .addChild(overlay)
                .addChild(rect(40, 20, Color.BLUE));
        poster.addElement(grid);

        BufferedImage image = poster.asImage();
        assertEquals(Color.RED.getRGB(), image.getRGB(10, 10));
        // blue should be in column 2 of first row
        assertEquals(Color.BLUE.getRGB(), image.getRGB(110, 10));
        assertEquals(Color.MAGENTA.getRGB(), image.getRGB(135, 135));
    }

    @Test
    public void testGridWithClipContent() {
        EasyPoster poster = new EasyPoster(300, 300);
        GridContainer grid = GridContainer.of(100, 100)
                .setCellWidth(80)
                .setCellHeight(80)
                .setClipContent(true)
                .setPosition(AbsolutePosition.of(Point.of(20, 20)))
                .addChild(rect(80, 80, Color.RED))
                .addChild(rect(80, 80, Color.BLUE));
        poster.addElement(grid);

        BufferedImage image = poster.asImage();
        assertEquals(Color.RED.getRGB(), image.getRGB(30, 30));
        assertEquals(Color.BLUE.getRGB(), image.getRGB(30, 115));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(30, 130));
    }
}
