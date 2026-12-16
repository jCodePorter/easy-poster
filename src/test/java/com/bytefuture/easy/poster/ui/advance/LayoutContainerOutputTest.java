package com.bytefuture.easy.poster.ui.advance;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.advance.ContainerElement;
import com.bytefuture.easy.poster.element.advance.FlexContainer;
import com.bytefuture.easy.poster.element.advance.GridContainer;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.JustifyContent;
import org.junit.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 容器、Flex 与 Grid 布局 UI 输出测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class LayoutContainerOutputTest {

    @Test
    public void testContainerAppearanceOutput() {
        EasyPoster poster = new EasyPoster(520, 300);
        poster.addElement(ContainerElement.of(460, 220)
                .setPadding(Margin.of(16))
                .setColor(Color.decode("#F5F7FA"))
                .setBorderSize(3)
                .setBorderColor(Color.decode("#4E7DF0"))
                .setCornerRadius(CornerRadius.of(18))
                .setPosition(AbsolutePosition.of(Point.of(30, 40))));
        assertTrue(poster.getElements().size() == 1);

        FlexContainer card = FlexContainer.of(420, 120)
                .setPadding(Margin.of(12))
                .setColor(Color.decode("#FFFFFF"))
                .setBorderSize(2)
                .setBorderColor(Color.decode("#333333"))
                .setCornerRadius(12)
                .setDirection(com.bytefuture.easy.poster.model.FlexDirection.COLUMN)
                .setGap(10)
                .setJustifyContent(JustifyContent.CENTER)
                .setAlignItems(ItemAlign.CENTER)
                .setPosition(AbsolutePosition.of(Point.of(50, 70)));
        card.addChild(new TextElement("Container 布局样张").setFontSize(28).setColor(Color.decode("#1F2D3D")));
        card.addChild(new RectangleElement(160, 24).setColor(Color.decode("#FF6B6B")));
        poster.addElement(card);

        BufferedImage image = poster.asImage();
        assertEquals(Color.decode("#F5F7FA").getRGB(), image.getRGB(40, 50));

        assertOutput(poster, "output/layout/layout_container_appearance.png");
    }

    @Test
    public void testContainerClipOutput() {
        EasyPoster poster = new EasyPoster(420, 290);
        poster.addTextElement("clip on").setFontSize(20).setColor(Color.decode("#1F2D3D"))
                .setPosition(AbsolutePosition.of(Point.of(50, 15)));
        poster.addTextElement("clip off").setFontSize(20).setColor(Color.decode("#1F2D3D"))
                .setPosition(AbsolutePosition.of(Point.of(240, 15)));

        ContainerElement<?> clipped = ContainerElement.of(180, 180)
                .setClipContent(true)
                .setCornerRadius(20)
                .setColor(Color.decode("#EEF4FF"))
                .setPosition(AbsolutePosition.of(Point.of(40, 45)));
        clipped.addChild(new RectangleElement(260, 260)
                .setColor(Color.decode("#4E7DF0"))
                .setPosition(AbsolutePosition.of(Point.of(30, 30))));
        poster.addElement(clipped);

        ContainerElement<?> unclipped = ContainerElement.of(180, 180)
                .setClipContent(false)
                .setCornerRadius(20)
                .setColor(Color.decode("#FFF3E0"))
                .setPosition(AbsolutePosition.of(Point.of(230, 45)));
        unclipped.addChild(new RectangleElement(260, 260)
                .setColor(Color.decode("#FF6B6B"))
                .setPosition(AbsolutePosition.of(Point.of(80, 60))));
        poster.addElement(unclipped);

        BufferedImage image = poster.asImage();
        assertEquals(Color.decode("#4E7DF0").getRGB(), image.getRGB(100, 100));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(25, 150));
        assertEquals(Color.decode("#FFF3E0").getRGB(), image.getRGB(240, 100));
        assertEquals(Color.decode("#FF6B6B").getRGB(), image.getRGB(415, 150));

        assertOutput(poster, "output/layout/layout_container_clip.png");
    }

    @Test
    public void testFlexWrapOutput() {
        EasyPoster poster = new EasyPoster(520, 360);
        poster.addTextElement("Flex wrap + justify + align").setFontSize(22).setColor(Color.decode("#1F2D3D"))
                .setPosition(AbsolutePosition.of(Point.of(30, 20)));
        FlexContainer flex = FlexContainer.of(460, 260)
                .setPadding(Margin.of(12))
                .setDirection(com.bytefuture.easy.poster.model.FlexDirection.ROW)
                .setGap(10)
                .setWrap(true)
                .setJustifyContent(JustifyContent.SPACE_BETWEEN)
                .setAlignItems(ItemAlign.CENTER)
                .setColor(Color.decode("#F5F7FA"))
                .setBorderSize(2)
                .setBorderColor(Color.decode("#CCCCCC"))
                .setPosition(AbsolutePosition.of(Point.of(30, 70)));
        String[] colors = {"#FF6B6B", "#4ECDC4", "#FFC542", "#4E7DF0", "#9B59B6"};
        for (int i = 0; i < colors.length; i++) {
            flex.addChild(new RectangleElement(120, 70)
                    .setColor(Color.decode(colors[i]))
                    .setCornerRadius(CornerRadius.of(10)));
        }
        poster.addElement(flex);

        assertOutput(poster, "output/layout/layout_flex_wrap.png");
    }

    @Test
    public void testGridAlignOutput() {
        EasyPoster poster = new EasyPoster(520, 380);
        poster.addTextElement("Grid align").setFontSize(22).setColor(Color.decode("#1F2D3D"))
                .setPosition(AbsolutePosition.of(Point.of(30, 20)));
        GridContainer grid = GridContainer.of(460, 280)
                .setPadding(Margin.of(12))
                .setColumns(3)
                .setGap(12)
                .setHorizontalAlign(ItemAlign.CENTER)
                .setVerticalAlign(ItemAlign.CENTER)
                .setColor(Color.decode("#F5F7FA"))
                .setBorderSize(2)
                .setBorderColor(Color.decode("#CCCCCC"))
                .setPosition(AbsolutePosition.of(Point.of(30, 70)));
        String[] colors = {"#FF6B6B", "#4ECDC4", "#FFC542", "#4E7DF0", "#9B59B6", "#2ECC71"};
        for (int i = 0; i < colors.length; i++) {
            grid.addChild(new RectangleElement(70, 50)
                    .setColor(Color.decode(colors[i]))
                    .setCornerRadius(CornerRadius.of(8)));
        }
        poster.addElement(grid);

        assertOutput(poster, "output/layout/layout_grid_align.png");
    }

    @Test
    public void testNestedLayoutOutput() {
        EasyPoster poster = new EasyPoster(560, 420);
        poster.addTextElement("Nested container / flex / grid").setFontSize(22)
                .setColor(Color.decode("#1F2D3D"))
                .setPosition(AbsolutePosition.of(Point.of(30, 20)));
        FlexContainer outer = FlexContainer.of(500, 320)
                .setPadding(Margin.of(16))
                .setGap(16)
                .setJustifyContent(JustifyContent.SPACE_BETWEEN)
                .setAlignItems(ItemAlign.CENTER)
                .setColor(Color.decode("#EEF4FF"))
                .setBorderSize(2)
                .setBorderColor(Color.decode("#4E7DF0"))
                .setPosition(AbsolutePosition.of(Point.of(30, 70)));
        GridContainer grid = GridContainer.of(220, 280)
                .setPadding(Margin.of(10))
                .setColumns(2)
                .setGap(10)
                .setHorizontalAlign(ItemAlign.CENTER)
                .setVerticalAlign(ItemAlign.CENTER)
                .setColor(Color.decode("#FFFFFF"))
                .setCornerRadius(12);
        for (int i = 0; i < 4; i++) {
            grid.addChild(new RectangleElement(50, 50).setColor(Color.decode("#FF6B6B")));
        }
        FlexContainer column = FlexContainer.of(220, 280)
                .setPadding(Margin.of(10))
                .setDirection(com.bytefuture.easy.poster.model.FlexDirection.COLUMN)
                .setGap(10)
                .setJustifyContent(JustifyContent.CENTER)
                .setAlignItems(ItemAlign.CENTER)
                .setColor(Color.decode("#FFFFFF"))
                .setCornerRadius(12);
        column.addChild(new RectangleElement(160, 50).setColor(Color.decode("#4ECDC4")));
        column.addChild(new TextElement("nested child").setFontSize(20).setColor(Color.BLACK).setZIndex(1));
        column.addChild(new RectangleElement(80, 40).setColor(Color.decode("#FFC542")));
        outer.addChild(grid).addChild(column);
        poster.addElement(outer);

        assertOutput(poster, "output/layout/layout_nested.png");
    }

    private void assertOutput(EasyPoster poster, String path) {
        new File("output/layout").mkdirs();
        File output = new File(path);
        poster.asFile("png", output.getPath());
        assertTrue(output.exists());
        assertTrue(output.length() > 0);
    }
}
