package com.bytefuture.easy.poster.ui.advance;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import org.junit.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 元素管理与 zIndex 层级 UI 输出测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class ElementManageOutputTest {

    @Test
    public void testZOrderOutput() {
        EasyPoster poster = new EasyPoster(500, 360);
        poster.addRectangleElement(220, 160)
                .setColor(Color.decode("#FF6B6B"))
                .setPosition(AbsolutePosition.of(Point.of(120, 100)))
                .setId("rect-high")
                .setZIndex(5);
        poster.addRectangleElement(220, 160)
                .setColor(Color.decode("#4ECDC4"))
                .setPosition(AbsolutePosition.of(Point.of(160, 120)))
                .setId("rect-low")
                .setZIndex(1);
        poster.addTextElement("zIndex: high over low")
                .setFontSize(24)
                .setColor(Color.BLACK)
                .setPosition(AbsolutePosition.of(Point.of(120, 30)))
                .setId("label")
                .setZIndex(10);

        BufferedImage image = poster.asImage();
        assertEquals(Color.decode("#FF6B6B").getRGB(), image.getRGB(140, 110));
        assertEquals(Color.decode("#4ECDC4").getRGB(), image.getRGB(340, 240));

        new File("output/layout").mkdirs();
        File output = new File("output/layout/element_manage_zorder.png");
        poster.asFile("png", output.getPath());
        assertTrue(output.exists());
        assertTrue(output.length() > 0);
    }

    @Test
    public void testElementManageUpdateReplaceOutput() {
        EasyPoster poster = new EasyPoster(500, 220);
        poster.addTextElement("before update")
                .setFontSize(30)
                .setColor(Color.DARK_GRAY)
                .setPosition(AbsolutePosition.of(Point.of(40, 40)))
                .setId("title")
                .setZIndex(1);
        poster.addRectangleElement(420, 8)
                .setColor(Color.decode("#4E7DF0"))
                .setPosition(AbsolutePosition.of(Point.of(40, 120)))
                .setId("bar")
                .setZIndex(2);

        poster.updateElement("title", element ->
                ((TextElement) element).setFontSize(34));
        TextElement replaced = new TextElement("after replace");
        replaced.setFontSize(30)
                .setColor(Color.decode("#1F2D3D"))
                .setPosition(AbsolutePosition.of(Point.of(40, 140)))
                .setZIndex(3);
        poster.replaceElement("bar", replaced);

        assertEquals("bar", replaced.getId());
        assertEquals(2, poster.getElements().size());

        new File("output/layout").mkdirs();
        File output = new File("output/layout/element_manage_update.png");
        poster.asFile("png", output.getPath());
        assertTrue(output.exists());
        assertTrue(output.length() > 0);
    }
}
