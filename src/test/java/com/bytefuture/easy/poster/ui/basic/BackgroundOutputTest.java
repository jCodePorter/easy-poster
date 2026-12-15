package com.bytefuture.easy.poster.ui.basic;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.geometry.Direction;
import com.bytefuture.easy.poster.geometry.RelativePosition;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.GradientDirection;
import com.bytefuture.easy.poster.options.Backgrounds;
import com.bytefuture.easy.poster.options.Fit;
import com.bytefuture.easy.poster.options.PosterOptions;
import org.junit.Test;

import java.awt.*;

/**
 * 背景 UI 输出测试
 *
 * @author biaoy
 * @since 2026/12/13
 */
public class BackgroundOutputTest {

    /**
     * 默认白色背景
     */
    @Test
    public void testWhiteBackground() {
        EasyPoster poster = new EasyPoster(400, 200);
        poster.addTextElement("白色背景")
                .setFontSize(32)
                .setPosition(RelativePosition.of(Direction.CENTER));

        poster.asFile("png", "output/background_white.png");
    }

    /**
     * 透明背景
     */
    @Test
    public void testTransparentBackground() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(400, 200)
                .background(Backgrounds.transparent())
                .build());
        poster.addCircleElement(60)
                .setColor(Color.ORANGE)
                .setPosition(RelativePosition.of(Direction.CENTER));

        poster.asFile("png", "output/background_transparent.png");
    }

    /**
     * 图片背景铺满
     */
    @Test
    public void testImageCoverBackground() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(400, 260)
                .background(Backgrounds.image("classpath:invite_code_bg.jpg", Fit.COVER))
                .build());
        poster.addTextElement("COVER")
                .setFontSize(36)
                .setColor(Color.WHITE)
                .setPosition(RelativePosition.of(Direction.CENTER));

        poster.asFile("png", "output/background_image_cover.png");
    }

    /**
     * 图片背景完整显示
     */
    @Test
    public void testImageContainBackground() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(400, 260)
                .background(Backgrounds.image("classpath:invite_code_bg.jpg", Fit.CONTAIN))
                .build());
        poster.addTextElement("CONTAIN")
                .setFontSize(36)
                .setColor(Color.BLACK)
                .setPosition(RelativePosition.of(Direction.CENTER));

        poster.asFile("png", "output/background_image_contain.png");
    }

    /**
     * 渐变背景
     */
    @Test
    public void testGradientBackground() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(400, 200)
                .background(Backgrounds.gradient(Gradient.of(
                        new String[]{"#FF6B6B", "#4ECDC4"}, GradientDirection.LEFT_RIGHT)))
                .build());
        poster.addTextElement("GRADIENT")
                .setFontSize(36)
                .setColor(Color.WHITE)
                .setPosition(RelativePosition.of(Direction.CENTER));

        poster.asFile("png", "output/background_gradient.png");
    }
}
