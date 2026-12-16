package com.bytefuture.easy.poster.element.advance;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.GradientDirection;
import com.bytefuture.easy.poster.model.Shadow;
import org.junit.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 通用容器功能测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class ContainerFunctionalTest {

    @Test
    public void testPaddingContentOriginAndChildPositionUnchanged() {
        EasyPoster poster = new EasyPoster(320, 220);
        RectangleElement child = new RectangleElement(40, 30);
        child.setColor(Color.BLUE);
        ContainerElement<?> container = ContainerElement.of(200, 120)
                .setPadding(Margin.of(10))
                .setColor(Color.RED)
                .setPosition(AbsolutePosition.of(Point.of(20, 30)))
                .addChild(child);
        poster.addElement(container);

        BufferedImage image = poster.asImage();
        assertEquals(Color.RED.getRGB(), image.getRGB(25, 35));
        assertEquals(Color.BLUE.getRGB(), image.getRGB(35, 45));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(35, 150));
        assertNull(child.getPosition());
    }

    @Test
    public void testClipContentCutsChildren() {
        EasyPoster poster = new EasyPoster(320, 320);
        RectangleElement child = new RectangleElement(120, 120);
        child.setColor(Color.BLUE);
        child.setPosition(AbsolutePosition.of(Point.of(60, 60)));
        ContainerElement<?> container = ContainerElement.of(100, 100)
                .setColor(Color.RED)
                .setClipContent(true)
                .setPosition(AbsolutePosition.of(Point.of(50, 50)))
                .addChild(child);
        poster.addElement(container);

        BufferedImage image = poster.asImage();
        assertEquals(Color.BLUE.getRGB(), image.getRGB(140, 140));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(180, 180));
    }

    @Test
    public void testBorderAndCornerRadius() {
        EasyPoster poster = new EasyPoster(260, 260);
        ContainerElement<?> container = ContainerElement.of(120, 120)
                .setColor(Color.WHITE)
                .setBorderSize(4)
                .setBorderColor(Color.BLUE)
                .setCornerRadius(CornerRadius.of(24))
                .setPosition(AbsolutePosition.of(Point.of(40, 40)));
        poster.addElement(container);

        BufferedImage image = poster.asImage();
        assertEquals(Color.WHITE.getRGB(), image.getRGB(42, 42));
        assertEquals(Color.BLUE.getRGB(), image.getRGB(100, 40));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(100, 100));
    }

    @Test
    public void testGradientAndShadow() {
        EasyPoster poster = new EasyPoster(320, 260);
        Gradient gradient = Gradient.of(new String[]{"#FF0000", "#0000FF"}, GradientDirection.LEFT_RIGHT);
        ContainerElement<?> container = ContainerElement.of(100, 100)
                .setGradient(gradient)
                .setShadow(Shadow.of(Color.BLACK, 8, 8, 0))
                .setPosition(AbsolutePosition.of(Point.of(40, 40)));
        poster.addElement(container);

        BufferedImage image = poster.asImage();
        int left = image.getRGB(50, 90);
        int right = image.getRGB(130, 90);
        assertTrue(new Color(left).getRed() > new Color(left).getBlue());
        assertTrue(new Color(right).getBlue() > new Color(right).getRed());
        assertEquals(Color.BLACK.getRGB(), image.getRGB(145, 145));
    }

    @Test
    public void testAlphaAndRotateUseOffscreenLayer() {
        EasyPoster poster = new EasyPoster(300, 300);
        ContainerElement<?> container = ContainerElement.of(160, 80)
                .setColor(Color.RED)
                .setAlpha(0.5F)
                .setPosition(AbsolutePosition.of(Point.of(40, 40)));
        poster.addElement(container);

        BufferedImage alphaImage = poster.asImage();
        Color blended = new Color(alphaImage.getRGB(100, 70));
        assertTrue(Math.abs(blended.getGreen() - 127) <= 2);
        assertTrue(Math.abs(blended.getBlue() - 127) <= 2);

        EasyPoster rotatedPoster = new EasyPoster(300, 300);
        rotatedPoster.addElement(ContainerElement.of(160, 40)
                .setColor(Color.RED)
                .setRotate(90)
                .setPosition(AbsolutePosition.of(Point.of(40, 100))));
        BufferedImage rotated = rotatedPoster.asImage();
        assertEquals(Color.RED.getRGB(), rotated.getRGB(120, 50));
        assertEquals(Color.RED.getRGB(), rotated.getRGB(120, 120));
        assertEquals(Color.WHITE.getRGB(), rotated.getRGB(190, 120));
    }

    @Test
    public void testInvalidPaddingThrows() {
        try {
            ContainerElement.of(100, 100).setPadding(Margin.of(-1));
            fail("expected exception");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("padding"));
        }
        try {
            ContainerElement.of(100, 100).setPadding(Margin.of(50));
            fail("expected exception");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("content"));
        }
        try {
            ContainerElement.of(0, 100);
            fail("expected exception");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("greater than 0"));
        }
    }

    @Test
    public void testNestedContainerOffset() {
        EasyPoster poster = new EasyPoster(300, 240);
        RectangleElement grandChild = new RectangleElement(30, 30);
        grandChild.setColor(Color.GREEN);
        ContainerElement<?> inner = ContainerElement.of(80, 80)
                .setPadding(Margin.of(5))
                .setColor(Color.BLUE)
                .addChild(grandChild);
        ContainerElement<?> outer = ContainerElement.of(180, 150)
                .setPadding(Margin.of(10))
                .setColor(Color.RED)
                .setPosition(AbsolutePosition.of(Point.of(30, 30)))
                .addChild(inner);
        poster.addElement(outer);

        BufferedImage image = poster.asImage();
        // outer origin (30,30) + padding (10,10) = inner origin (40,40); inner padding (5,5) => grandchild (45,45)
        assertEquals(Color.GREEN.getRGB(), image.getRGB(55, 55));
        assertEquals(Color.BLUE.getRGB(), image.getRGB(42, 42));
        assertEquals(Color.RED.getRGB(), image.getRGB(35, 35));
        assertNotEquals(Color.WHITE.getRGB(), image.getRGB(55, 55));
    }
}
