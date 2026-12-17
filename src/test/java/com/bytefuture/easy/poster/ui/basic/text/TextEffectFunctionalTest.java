package com.bytefuture.easy.poster.ui.basic.text;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.style.TextOverflow;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.GradientDirection;
import com.bytefuture.easy.poster.model.Shadow;
import com.bytefuture.easy.poster.model.TextSpan;
import com.bytefuture.easy.poster.model.TextStroke;
import org.junit.Test;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 文本阴影与描边功能测试及 UI 输出测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextEffectFunctionalTest {

    @Test
    public void testStrokeValidationAndStyleAccessor() {
        try {
            TextStroke.of((Color) null, 2);
            fail("null color should be rejected");
        } catch (RuntimeException expected) {
            // expected
        }
        try {
            TextStroke.of(Color.RED, 0);
            fail("zero width should be rejected");
        } catch (RuntimeException expected) {
            // expected
        }
        try {
            TextStroke.of((String) null, 2);
            fail("null hex color should be rejected");
        } catch (RuntimeException expected) {
            // expected
        }
        try {
            TextStroke.of("#FF0000", -1);
            fail("negative width should be rejected");
        } catch (RuntimeException expected) {
            // expected
        }

        EasyPoster poster = new EasyPoster(120, 80);
        TextElement element = poster.addTextElement("A").setTextStroke("#FF0000", 3);
        assertNotNull(element.getBlockStyle().getStroke());
        assertEquals(Color.RED, element.getBlockStyle().getStroke().getColor());
        assertEquals(3, element.getBlockStyle().getStroke().getWidth());
        assertEquals(Color.RED, element.getBlockStyle().copy().getStroke().getColor());
    }

    @Test
    public void testShadowOffsetAndBlurPixels() {
        int width = 320;
        int height = 220;
        EasyPoster basePoster = createSingleGlyphPoster(width, height, "H", null, null);
        BufferedImage base = basePoster.asImage();

        Shadow offsetShadow = Shadow.of(new Color(255, 0, 0), 10, 12, 0);
        EasyPoster shadowPoster = createSingleGlyphPoster(width, height, "H", offsetShadow, null);
        BufferedImage withShadow = shadowPoster.asImage();

        boolean offsetVerified = false;
        for (int y = 20; y < height - 30 && !offsetVerified; y++) {
            for (int x = 20; x < width - 30; x++) {
                if (!isBlack(base, x, y)) {
                    continue;
                }
                if (!isWhite(base, x + 10, y + 12)) {
                    continue;
                }
                int rgb = withShadow.getRGB(x + 10, y + 12);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                if (r > 180 && g < 80 && b < 80) {
                    offsetVerified = true;
                    break;
                }
            }
        }
        assertTrue("shadow should appear at configured offset", offsetVerified);

        int[] baseBounds = colorBounds(base, 0, 0, width, height, new ColorPredicate() {
            @Override
            public boolean test(int r, int g, int b) {
                return r < 80 && g < 80 && b < 80;
            }
        });
        assertNotNull(baseBounds);

        Shadow blurShadow = Shadow.of("#FF0000", 0, 0, 6);
        EasyPoster blurPoster = createSingleGlyphPoster(width, height, "H", blurShadow, null);
        BufferedImage blurred = blurPoster.asImage();
        final int[] redCount = {0};
        int[] redBounds = colorBounds(blurred, 0, 0, width, height, new ColorPredicate() {
            @Override
            public boolean test(int r, int g, int b) {
                boolean red = r - g > 20 && r - b > 20;
                if (red) {
                    redCount[0]++;
                }
                return red;
            }
        });
        assertNotNull(redBounds);
        assertTrue("blurred shadow should produce red pixels", redCount[0] > 100);
        assertTrue("blurred shadow should spread left", redBounds[0] < baseBounds[0] - 1);
        assertTrue("blurred shadow should spread right", redBounds[2] > baseBounds[2] + 1);
        assertTrue("blurred shadow should spread top", redBounds[1] < baseBounds[1] - 1);
        assertTrue("blurred shadow should spread bottom", redBounds[3] > baseBounds[3] + 1);
    }

    @Test
    public void testStrokeColorWidthAndLayerOrder() {
        int width = 260;
        int height = 220;
        EasyPoster thinPoster = createSingleGlyphPoster(width, height, "S", null, TextStroke.of("#FF0000", 4));
        BufferedImage thin = thinPoster.asImage();
        final int[] thinRed = {0};
        colorBounds(thin, 0, 0, width, height, new ColorPredicate() {
            @Override
            public boolean test(int r, int g, int b) {
                if (r > 180 && g < 90 && b < 90) {
                    thinRed[0]++;
                    return true;
                }
                return false;
            }
        });
        int[] blackBounds = colorBounds(thin, 0, 0, width, height, new ColorPredicate() {
            @Override
            public boolean test(int r, int g, int b) {
                return r < 50 && g < 50 && b < 50;
            }
        });
        assertTrue("stroke should draw red pixels", thinRed[0] > 50);
        assertNotNull("fill should remain visible inside stroke", blackBounds);

        EasyPoster thickPoster = createSingleGlyphPoster(width, height, "S", null, TextStroke.of("#FF0000", 10));
        BufferedImage thick = thickPoster.asImage();
        final int[] thickRed = {0};
        colorBounds(thick, 0, 0, width, height, new ColorPredicate() {
            @Override
            public boolean test(int r, int g, int b) {
                if (r > 180 && g < 90 && b < 90) {
                    thickRed[0]++;
                    return true;
                }
                return false;
            }
        });
        assertTrue("thicker stroke should cover more pixels", thickRed[0] > thinRed[0] * 3 / 2);

        Shadow shadow = Shadow.of("#FF0000", 12, 14, 0);
        TextStroke stroke = TextStroke.of("#0000FF", 6);
        EasyPoster layeredPoster = createSingleGlyphPoster(width, height, "S", shadow, stroke);
        BufferedImage layered = layeredPoster.asImage();
        assertTrue("shadow red layer should exist",
                countPixels(layered, 0, 0, width, height, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 180 && g < 90 && b < 90;
                    }
                }) > 50);
        assertTrue("stroke blue layer should exist",
                countPixels(layered, 0, 0, width, height, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return b > 180 && r < 90 && g < 90;
                    }
                }) > 50);
        assertTrue("fill black layer should exist",
                countPixels(layered, 0, 0, width, height, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r < 50 && g < 50 && b < 50;
                    }
                }) > 50);
    }

    @Test
    public void testGradientWithStrokeAndShadow() {
        EasyPoster poster = new EasyPoster(620, 260);
        poster.addTextElement("GRADIENT")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 72))
                .setFontSize(72)
                .setGradient(Gradient.of(new String[]{"#FF0000", "#0000FF"}, GradientDirection.LEFT_RIGHT))
                .setTextStroke("#FFFFFF", 4)
                .setShadow(Shadow.of("#66000000", 5, 6, 4))
                .setPosition(AbsolutePosition.of(Point.of(60, 75)));

        BufferedImage image = poster.asImage();
        assertTrue("gradient should contain red fill pixels",
                countPixels(image, 40, 40, 580, 200, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 170 && r - g > 70 && r - b > 70;
                    }
                }) > 80);
        assertTrue("gradient should contain blue fill pixels",
                countPixels(image, 40, 40, 580, 200, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return b > 170 && b - r > 70 && b - g > 70;
                    }
                }) > 80);
        writeOutput(poster, "output/text/text_effects_gradient.png");
    }

    @Test
    public void testLetterSpacingMultiSpanAndBackground() {
        int width = 600;
        int height = 220;
        EasyPoster noSpacing = createMultiSpanPoster(width, height, 0);
        ByteBounds noSpacingBounds = coloredTextBounds(noSpacing.asImage(), width, height);
        EasyPoster spaced = createMultiSpanPoster(width, height, 12);
        BufferedImage spacedImage = spaced.asImage();
        ByteBounds spacedBounds = coloredTextBounds(spacedImage, width, height);
        assertNotNull(noSpacingBounds);
        assertNotNull(spacedBounds);
        assertTrue("letter spacing should widen outlined text",
                spacedBounds.maxX - spacedBounds.minX > noSpacingBounds.maxX - noSpacingBounds.minX + 20);
        assertTrue("first span fill should remain visible",
                countPixels(spacedImage, 0, 0, width, height, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 170 && g < 90 && b < 90;
                    }
                }) > 50);
        assertTrue("second span fill should remain visible",
                countPixels(spacedImage, 0, 0, width, height, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return b > 170 && r < 90 && g < 90;
                    }
                }) > 50);
        writeOutput(spaced, "output/text/text_effects_multispan.png");

        EasyPoster backgroundPoster = new EasyPoster(360, 160);
        backgroundPoster.addElement(TextElement.of(
                        TextSpan.of("背景盒").setBackgroundColor(new Color(255, 220, 0)).setBackgroundPadding(8))
                .setFont(new Font(Font.DIALOG, Font.BOLD, 44))
                .setFontSize(44)
                .setTextStroke("#FF0000", 4)
                .setShadow(Shadow.of("#0000FF", 4, 5, 0))
                .setPosition(AbsolutePosition.of(Point.of(60, 50))));
        BufferedImage backgroundImage = backgroundPoster.asImage();
        assertTrue("background box should stay visible",
                countPixels(backgroundImage, 0, 0, 360, 160, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 230 && g > 190 && g < 240 && b < 60;
                    }
                }) > 100);
    }

    @Test
    public void testVerticalTextEffectsAndCombinedShowcase() {
        EasyPoster verticalPoster = new EasyPoster(300, 320);
        verticalPoster.addTextElement("竖排特效")
                .vertical()
                .setFont(new Font(Font.DIALOG, Font.BOLD, 44))
                .setFontSize(44)
                .setTextStroke("#FF0000", 5)
                .setShadow(Shadow.of("#0000FF", 6, 7, 0))
                .setPosition(AbsolutePosition.of(Point.of(120, 70)));
        BufferedImage verticalImage = verticalPoster.asImage();
        assertTrue("vertical stroke should render red pixels",
                countPixels(verticalImage, 0, 0, 300, 320, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 180 && g < 90 && b < 90;
                    }
                }) > 80);
        assertTrue("vertical shadow should render blue pixels",
                countPixels(verticalImage, 0, 0, 300, 320, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return b > 180 && r < 90 && g < 90;
                    }
                }) > 50);
        assertTrue("vertical fill should render black pixels",
                countPixels(verticalImage, 0, 0, 300, 320, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r < 50 && g < 50 && b < 50;
                    }
                }) > 80);
        writeOutput(verticalPoster, "output/text/text_effects_vertical.png");

        EasyPoster showcase = new EasyPoster(760, 420);
        showcase.addTextElement("阴影 SHADOW")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 48))
                .setFontSize(48)
                .setShadow(Shadow.of("#66000000", 5, 6, 5))
                .setPosition(AbsolutePosition.of(Point.of(50, 72)));
        showcase.addTextElement("描边 STROKE")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 48))
                .setFontSize(48)
                .setColor("#1A1A1A")
                .setTextStroke("#FFFFFF", 4)
                .setShadow(Shadow.of("#3366CCCC", 3, 4, 3))
                .setPosition(AbsolutePosition.of(Point.of(50, 148)));
        showcase.addTextElement("渐变+描边+阴影")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 48))
                .setFontSize(48)
                .setGradient(Gradient.of(new String[]{"#FF6A00", "#EE0979"}, GradientDirection.LEFT_RIGHT))
                .setTextStroke("#FFFFFF", 3)
                .setShadow(Shadow.of("#66000000", 4, 5, 4))
                .setPosition(AbsolutePosition.of(Point.of(50, 224)));
        showcase.addTextElement("多行阴影描边\n第二行文本")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 40))
                .setFontSize(40)
                .setLineHeight(54)
                .setUnderline(true)
                .setColor("#222222")
                .setTextStroke("#FFB000", 4)
                .setShadow(Shadow.of("#33000000", 4, 5, 3))
                .setPosition(AbsolutePosition.of(Point.of(50, 310)));
        writeOutput(showcase, "output/text/text_effects.png");
    }

    @Test
    public void testClipLimitsShadowAndStrokeLayer() {
        EasyPoster poster = new EasyPoster(300, 220);
        poster.addTextElement("CLIP特效")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 30))
                .setFontSize(30)
                .setLineHeight(40)
                .setWidth(190)
                .setHeight(24)
                .setTextOverflow(TextOverflow.CLIP)
                .setTextStroke("#FF0000", 4)
                .setShadow(Shadow.of("#0000FF", 8, 8, 0))
                .setPosition(AbsolutePosition.of(Point.of(40, 50)));
        BufferedImage image = poster.asImage();
        assertTrue("effect content inside box should be visible",
                countPixels(image, 40, 50, 230, 74, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r < 240 || g < 240 || b < 240;
                    }
                }) > 0);
        assertEquals("shadow and stroke must be clipped outside text box",
                0, countPixels(image, 0, 75, 300, 220, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r < 250 || g < 250 || b < 250;
                    }
                }));
        assertFalse(hasNonWhite(image, 0, 75, 300, 220));
    }

    private EasyPoster createSingleGlyphPoster(int width, int height, String text, Shadow shadow, TextStroke stroke) {
        EasyPoster poster = new EasyPoster(width, height);
        TextElement element = poster.addTextElement(text)
                .setFont(new Font(Font.DIALOG, Font.BOLD, 96))
                .setFontSize(96)
                .setColor(Color.BLACK)
                .setPosition(AbsolutePosition.of(Point.of(80, 150)));
        if (shadow != null) {
            element.setShadow(shadow);
        }
        if (stroke != null) {
            element.setTextStroke(stroke);
        }
        return poster;
    }

    private EasyPoster createMultiSpanPoster(int width, int height, int letterSpacing) {
        EasyPoster poster = new EasyPoster(width, height);
        poster.addElement(TextElement.of(
                        TextSpan.of("AB").setColor(new Color(220, 30, 30))
                                .setLetterSpacing(letterSpacing),
                        TextSpan.of("CD").setColor(new Color(30, 60, 220))
                                .setLetterSpacing(letterSpacing))
                .setFont(new Font(Font.DIALOG, Font.BOLD, 76))
                .setFontSize(76)
                .setLetterSpacing(letterSpacing)
                .setTextStroke("#FFCC00", 4)
                .setShadow(Shadow.of("#66000000", 4, 5, 3))
                .setPosition(AbsolutePosition.of(Point.of(50, 100))));
        return poster;
    }

    private ByteBounds coloredTextBounds(BufferedImage image, int width, int height) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                boolean colored = r < 220 || g < 220 || b < 220;
                if (colored) {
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
        ByteBounds bounds = new ByteBounds();
        bounds.minX = minX;
        bounds.minY = minY;
        bounds.maxX = maxX;
        bounds.maxY = maxY;
        return bounds;
    }

    private int countPixels(BufferedImage image, int x1, int y1, int x2, int y2, ColorPredicate predicate) {
        int count = 0;
        for (int y = Math.max(0, y1); y < Math.min(image.getHeight(), y2); y++) {
            for (int x = Math.max(0, x1); x < Math.min(image.getWidth(), x2); x++) {
                int rgb = image.getRGB(x, y);
                if (predicate.test((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF)) {
                    count++;
                }
            }
        }
        return count;
    }

    private int[] colorBounds(BufferedImage image, int x1, int y1, int x2, int y2, ColorPredicate predicate) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = -1;
        int maxY = -1;
        for (int y = Math.max(0, y1); y < Math.min(image.getHeight(), y2); y++) {
            for (int x = Math.max(0, x1); x < Math.min(image.getWidth(), x2); x++) {
                int rgb = image.getRGB(x, y);
                if (predicate.test((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF)) {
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

    private boolean hasNonWhite(BufferedImage image, int x1, int y1, int x2, int y2) {
        return countPixels(image, x1, y1, x2, y2, new ColorPredicate() {
            @Override
            public boolean test(int r, int g, int b) {
                return r < 250 || g < 250 || b < 250;
            }
        }) > 0;
    }

    private boolean isBlack(BufferedImage image, int x, int y) {
        int rgb = image.getRGB(x, y);
        return ((rgb >> 16) & 0xFF) < 20 && ((rgb >> 8) & 0xFF) < 20 && (rgb & 0xFF) < 20;
    }

    private boolean isWhite(BufferedImage image, int x, int y) {
        int rgb = image.getRGB(x, y);
        return ((rgb >> 16) & 0xFF) > 240 && ((rgb >> 8) & 0xFF) > 240 && (rgb & 0xFF) > 240;
    }

    private void writeOutput(EasyPoster poster, String path) {
        new File("output/text").mkdirs();
        File file = new File(path);
        poster.asFile("png", file.getPath());
        assertTrue(file.exists());
        assertTrue(file.length() > 0);
    }

    private interface ColorPredicate {
        boolean test(int r, int g, int b);
    }

    private static class ByteBounds {
        int minX;
        int minY;
        int maxX;
        int maxY;
    }
}
