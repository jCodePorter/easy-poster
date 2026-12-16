package com.bytefuture.easy.poster.element.advance;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.LocalAbsolutePosition;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.FlexDirection;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.JustifyContent;
import org.junit.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Flex 容器功能测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class FlexContainerTest {

    private RectangleElement rect(int width, int height, Color color) {
        RectangleElement rect = new RectangleElement(width, height);
        rect.setColor(color);
        return rect;
    }

    @Test
    public void testRowLayoutWithPaddingAndGap() {
        EasyPoster poster = new EasyPoster(360, 160);
        RectangleElement first = rect(40, 20, Color.RED);
        RectangleElement second = rect(40, 20, Color.BLUE);
        FlexContainer flex = FlexContainer.of(300, 100)
                .setPadding(Margin.of(10))
                .setGap(10)
                .setDirection(FlexDirection.ROW)
                .setPosition(AbsolutePosition.of(Point.of(10, 10)))
                .addChild(first)
                .addChild(second);
        poster.addElement(flex);

        BufferedImage image = poster.asImage();
        assertEquals(Color.RED.getRGB(), image.getRGB(25, 25));
        assertEquals(Color.BLUE.getRGB(), image.getRGB(75, 25));
        assertNull(first.getPosition());
        assertNull(second.getPosition());
    }

    @Test
    public void testColumnJustifyCenterAndAlignCenter() {
        EasyPoster poster = new EasyPoster(300, 300);
        RectangleElement first = rect(40, 20, Color.RED);
        RectangleElement second = rect(20, 30, Color.BLUE);
        FlexContainer flex = FlexContainer.of(200, 200)
                .setDirection(FlexDirection.COLUMN)
                .setGap(10)
                .setJustifyContent(JustifyContent.CENTER)
                .setAlignItems(ItemAlign.CENTER)
                .addChild(first)
                .addChild(second);
        poster.addElement(flex);

        BufferedImage image = poster.asImage();
        // used main = 20+10+30 = 60 => leading = 70; cross line width = 40
        assertEquals(Color.RED.getRGB(), image.getRGB(20, 80));
        assertEquals(Color.BLUE.getRGB(), image.getRGB(20, 110));
    }

    @Test
    public void testWrapLines() {
        EasyPoster poster = new EasyPoster(200, 200);
        RectangleElement first = rect(60, 20, Color.RED);
        RectangleElement second = rect(60, 20, Color.GREEN);
        RectangleElement third = rect(60, 20, Color.BLUE);
        FlexContainer flex = FlexContainer.of(100, 100)
                .setGap(10)
                .setWrap(true)
                .addChild(first)
                .addChild(second)
                .addChild(third);
        poster.addElement(flex);

        BufferedImage image = poster.asImage();
        assertEquals(Color.RED.getRGB(), image.getRGB(25, 10));
        assertEquals(Color.GREEN.getRGB(), image.getRGB(25, 40));
        assertEquals(Color.BLUE.getRGB(), image.getRGB(25, 70));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(80, 10));
    }

    @Test
    public void testOutOfFlowLocalAbsoluteChild() {
        EasyPoster poster = new EasyPoster(240, 160);
        RectangleElement flow = rect(40, 20, Color.RED);
        RectangleElement overlay = rect(30, 30, Color.GREEN);
        overlay.setPosition(LocalAbsolutePosition.of(Point.of(100, 40)));
        FlexContainer flex = FlexContainer.of(200, 100)
                .addChild(flow)
                .addChild(overlay);
        poster.addElement(flex);

        BufferedImage image = poster.asImage();
        assertEquals(Color.RED.getRGB(), image.getRGB(10, 10));
        assertEquals(Color.GREEN.getRGB(), image.getRGB(115, 55));
    }

    @Test
    public void testNestedFlexLayout() {
        EasyPoster poster = new EasyPoster(400, 240);
        RectangleElement a = rect(30, 20, Color.RED);
        RectangleElement b = rect(30, 20, Color.BLUE);
        FlexContainer inner = FlexContainer.of(120, 60)
                .setGap(10)
                .addChild(a)
                .addChild(b);
        RectangleElement c = rect(20, 20, Color.GREEN);
        FlexContainer outer = FlexContainer.of(300, 120)
                .setPadding(Margin.of(20))
                .setPosition(AbsolutePosition.of(Point.of(20, 20)))
                .addChild(c)
                .addChild(inner);
        poster.addElement(outer);

        BufferedImage image = poster.asImage();
        // outer content origin (40,40); c at (0,0), inner flow after c width20+gap0 => x=20, y=0
        assertEquals(Color.GREEN.getRGB(), image.getRGB(50, 50));
        assertEquals(Color.RED.getRGB(), image.getRGB(75, 50));
        assertEquals(Color.BLUE.getRGB(), image.getRGB(115, 50));
    }
}
