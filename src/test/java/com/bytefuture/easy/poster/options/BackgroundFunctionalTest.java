package com.bytefuture.easy.poster.options;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.GradientDirection;
import org.junit.Test;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 背景功能测试
 *
 * @author biaoy
 * @since 2026/12/13
 */
public class BackgroundFunctionalTest {

    /**
     * 渲染并读取图片
     *
     * @param options 画布配置
     * @return 渲染结果
     * @throws Exception 渲染失败
     */
    private BufferedImage render(PosterOptions options) throws Exception {
        byte[] bytes = new EasyPoster(options).asBytes("png");
        return ImageIO.read(new ByteArrayInputStream(bytes));
    }

    /**
     * 默认背景为白色
     */
    @Test
    public void testDefaultBackgroundIsWhite() throws Exception {
        BufferedImage image = render(PosterOptions.builder().size(40, 30).build());

        int rgb = image.getRGB(0, 0);
        assertColor(Color.WHITE, rgb);
        assertEquals(255, (rgb >>> 24) & 0xFF);
    }

    /**
     * 透明背景保留透明通道
     */
    @Test
    public void testTransparentBackground() throws Exception {
        BufferedImage image = render(PosterOptions.builder()
                .size(40, 30)
                .background(Backgrounds.transparent())
                .build());

        assertEquals(0, (image.getRGB(0, 0) >>> 24) & 0xFF);
    }

    /**
     * 纯色背景
     */
    @Test
    public void testSolidBackground() throws Exception {
        BufferedImage image = render(PosterOptions.builder()
                .size(40, 30)
                .background(Backgrounds.solid(new Color(10, 20, 30)))
                .build());

        assertColor(new Color(10, 20, 30), image.getRGB(20, 15));
    }

    /**
     * 图片背景铺满
     */
    @Test
    public void testImageBackgroundCover() throws Exception {
        BufferedImage image = render(PosterOptions.builder()
                .size(300, 100)
                .background(Backgrounds.image("classpath:invite_code_bg.jpg", Fit.COVER))
                .build());

        assertEquals(255, (image.getRGB(0, 0) >>> 24) & 0xFF);
    }

    /**
     * 图片背景等比完整显示，不足部分留白
     */
    @Test
    public void testImageBackgroundContainLeavesWhite() throws Exception {
        BufferedImage image = render(PosterOptions.builder()
                .size(300, 100)
                .background(Backgrounds.image("classpath:invite_code_bg.jpg", Fit.CONTAIN))
                .build());

        assertColor(Color.WHITE, image.getRGB(0, 0));
    }

    /**
     * 渐变背景
     */
    @Test
    public void testGradientBackground() throws Exception {
        BufferedImage image = render(PosterOptions.builder()
                .size(200, 40)
                .background(Backgrounds.gradient(Gradient.of(
                        new Color[]{Color.RED, Color.BLUE}, GradientDirection.LEFT_RIGHT)))
                .build());

        int left = image.getRGB(0, 20);
        int right = image.getRGB(199, 20);
        assertTrue(((left >> 16) & 0xFF) > 200);
        assertTrue((right & 0xFF) > 200);
    }

    private void assertColor(Color expected, int actualRgb) {
        assertEquals(expected.getRed(), (actualRgb >> 16) & 0xFF);
        assertEquals(expected.getGreen(), (actualRgb >> 8) & 0xFF);
        assertEquals(expected.getBlue(), actualRgb & 0xFF);
    }
}
