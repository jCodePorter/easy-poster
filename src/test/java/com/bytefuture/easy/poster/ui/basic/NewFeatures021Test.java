package com.bytefuture.easy.poster.ui.basic;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.ImageElement;
import com.bytefuture.easy.poster.element.basic.LineElement;
import com.bytefuture.easy.poster.geometry.Direction;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.RelativePosition;
import com.bytefuture.easy.poster.model.*;
import org.junit.Test;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Arrays;

/**
 * 新功能测试
 *
 * @author biaoy
 * @since 2026/06/02
 */
public class NewFeatures021Test {

    // ==================== CircleElement ====================

    /**
     * 圆形：独立边框色 + 虚线边框
     */
    @Test
    public void testCircleBorderColorAndStyle() {
        EasyPoster poster = new EasyPoster(500, 200);
        poster.addCircleElement(80)
                .setColor(Color.PINK)
                .setBorderColor(Color.RED)
                .setBorderSize(5)
                .setBorderStyle(LineStyle.DASH)
                .setPosition(Point.of(80, 20));
        poster.addCircleElement(80)
                .setColor(Color.CYAN)
                .setBorderColor(Color.BLUE)
                .setBorderSize(5)
                .setBorderStyle(LineStyle.DOT)
                .setPosition(Point.of(320, 20));
        poster.asFile("png", "output/new_feature_circle_border.png");
    }

    /**
     * 圆形：旋转 + 透明度
     */
    @Test
    public void testCircleRotateAndAlpha() {
        EasyPoster poster = new EasyPoster(500, 300);
        poster.addOvalElement(150, 80)
                .setColor(Color.ORANGE)
                .setRotate(30)
                .setPosition(Point.of(50, 100));
        poster.addOvalElement(150, 80)
                .setColor(Color.MAGENTA)
                .setAlpha(0.4f)
                .setPosition(Point.of(280, 100));
        poster.asFile("png", "output/new_feature_circle_rotate_alpha.png");
    }

    /**
     * 圆形：阴影
     */
    @Test
    public void testCircleShadow() {
        EasyPoster poster = new EasyPoster(500, 300);
        poster.addCircleElement(80)
                .setColor(Color.ORANGE)
                .setShadow(Shadow.of(Color.GRAY, 5, 5, 10))
                .setPosition(Point.of(90, 80));
        poster.addCircleElement(80)
                .setColor(Color.PINK)
                .setBorderSize(5)
                .setBorderColor(Color.RED)
                .setShadow(Shadow.of(Color.BLUE, 8, 8, 0))
                .setPosition(Point.of(310, 80));
        poster.asFile("png", "output/new_feature_circle_shadow.png");
    }

    // ==================== RectangleElement ====================

    /**
     * 矩形：独立边框色 + 虚线边框
     */
    @Test
    public void testRectangleBorderColorAndStyle() {
        EasyPoster poster = new EasyPoster(500, 200);
        poster.addRectangleElement(150, 100)
                .setColor(Color.PINK)
                .setBorderColor(Color.RED)
                .setBorderSize(4)
                .setBorderStyle(LineStyle.DASH_DOT)
                .setArc(20)
                .setPosition(Point.of(60, 50));
        poster.addRectangleElement(150, 100)
                .setColor(Color.CYAN)
                .setBorderColor(Color.BLUE)
                .setBorderSize(4)
                .setBorderStyle(LineStyle.DASH)
                .setArc(20)
                .setPosition(Point.of(290, 50));
        poster.asFile("png", "output/new_feature_rect_border.png");
    }

    /**
     * 矩形：旋转 + 透明度
     */
    @Test
    public void testRectangleRotateAndAlpha() {
        EasyPoster poster = new EasyPoster(500, 300);
        poster.addRectangleElement(120, 80)
                .setColor(Color.ORANGE)
                .setRotate(25)
                .setArc(15)
                .setPosition(Point.of(70, 100));
        poster.addRectangleElement(120, 80)
                .setColor(Color.BLUE)
                .setAlpha(0.4f)
                .setArc(15)
                .setPosition(Point.of(300, 100));
        poster.asFile("png", "output/new_feature_rect_rotate_alpha.png");
    }

    /**
     * 矩形：阴影
     */
    @Test
    public void testRectangleShadow() {
        EasyPoster poster = new EasyPoster(500, 300);
        poster.addRectangleElement(150, 100)
                .setColor(Color.WHITE)
                .setShadow(Shadow.of(Color.GRAY, 6, 6, 8))
                .setArc(10)
                .setPosition(Point.of(60, 90));
        poster.addRectangleElement(150, 100)
                .setColor(Color.PINK)
                .setBorderSize(4)
                .setBorderColor(Color.RED)
                .setShadow(Shadow.of(Color.BLUE, 8, 8, 0))
                .setArc(10)
                .setPosition(Point.of(290, 90));
        poster.asFile("png", "output/new_feature_rect_shadow.png");
    }

    /**
     * 矩形：四角独立圆角
     */
    @Test
    public void testRectangleCornerRadius() {
        EasyPoster poster = new EasyPoster(600, 400);
        poster.addRectangleElement(150, 100)
                .setColor(Color.PINK)
                .setCornerRadius(CornerRadius.of(0, 30, 0, 30))
                .setPosition(Point.of(30, 150));
        poster.addRectangleElement(150, 100)
                .setColor(Color.CYAN)
                .setCornerRadius(CornerRadius.of(30, 0, 30, 0))
                .setPosition(Point.of(225, 150));
        poster.addRectangleElement(150, 100)
                .setColor(Color.ORANGE)
                .setCornerRadius(CornerRadius.of(40, 10, 40, 10))
                .setBorderSize(4)
                .setBorderColor(Color.RED)
                .setPosition(Point.of(420, 150));
        poster.asFile("png", "output/new_feature_rect_corner_radius.png");
    }

    /**
     * 矩形：径向渐变
     */
    @Test
    public void testRectangleRadialGradient() {
        EasyPoster poster = new EasyPoster(500, 300);
        poster.addRectangleElement(300, 200)
                .setGradient(Gradient.of(new String[]{"#FF6B6B", "#4ECDC4", "#FFE66D"}, GradientDirection.TOP_BOTTOM).radial())
                .setArc(20)
                .setPosition(RelativePosition.of(Direction.CENTER));
        poster.asFile("png", "output/new_feature_rect_radial_gradient.png");
    }

    // ==================== LineElement ====================

    /**
     * 线段：箭头
     */
    @Test
    public void testLineArrow() {
        EasyPoster poster = new EasyPoster(500, 300);
        poster.addLineElement(Point.of(50, 50), Point.of(200, 50))
                .setBorderSize(3)
                .setColor(Color.RED)
                .setArrow(ArrowDirection.END);
        poster.addLineElement(Point.of(50, 100), Point.of(200, 100))
                .setBorderSize(3)
                .setColor(Color.BLUE)
                .setArrow(ArrowDirection.START);
        poster.addLineElement(Point.of(50, 150), Point.of(200, 150))
                .setBorderSize(3)
                .setColor(Color.GREEN)
                .setArrow(ArrowDirection.BOTH);
        poster.addLineElement(Point.of(50, 200), Point.of(400, 50))
                .setBorderSize(3)
                .setColor(Color.ORANGE)
                .setArrow(ArrowDirection.END)
                .setArrowSize(15);
        poster.asFile("png", "output/new_feature_line_arrow.png");
    }

    /**
     * 线段：折线/多段线
     */
    @Test
    public void testLinePolyline() {
        EasyPoster poster = new EasyPoster(500, 300);
        poster.addElement(new LineElement(Arrays.asList(
                Point.of(50, 250),
                Point.of(150, 50),
                Point.of(250, 200),
                Point.of(350, 50),
                Point.of(450, 250)
        )).setBorderSize(3).setColor(Color.BLUE).setArrow(ArrowDirection.END));
        poster.asFile("png", "output/new_feature_line_polyline.png");
    }

    /**
     * 线段：端点样式
     */
    @Test
    public void testLineCap() {
        EasyPoster poster = new EasyPoster(500, 300);
        poster.addLineElement(Point.of(50, 50), Point.of(400, 50))
                .setBorderSize(15)
                .setColor(Color.RED)
                .setLineCap(LineCap.BUTT);
        poster.addLineElement(Point.of(50, 120), Point.of(400, 120))
                .setBorderSize(15)
                .setColor(Color.BLUE)
                .setLineCap(LineCap.ROUND);
        poster.addLineElement(Point.of(50, 190), Point.of(400, 190))
                .setBorderSize(15)
                .setColor(Color.GREEN)
                .setLineCap(LineCap.SQUARE);
        poster.asFile("png", "output/new_feature_line_cap.png");
    }

    /**
     * 线段：渐变色
     */
    @Test
    public void testLineGradient() {
        EasyPoster poster = new EasyPoster(500, 300);
        poster.addLineElement(Point.of(50, 100), Point.of(450, 100))
                .setBorderSize(6)
                .setGradient(Gradient.of(new String[]{"#FF0000", "#00FF00", "#0000FF"}, GradientDirection.LEFT_RIGHT));
        poster.addLineElement(Point.of(50, 150), Point.of(450, 50))
                .setBorderSize(6)
                .setGradient(Gradient.of(new String[]{"#FF6B6B", "#4ECDC4"}, GradientDirection.LEFT_RIGHT));
        poster.asFile("png", "output/new_feature_line_gradient.png");
    }

    /**
     * 线段：自定义虚线 + 旋转
     */
    @Test
    public void testLineDashAndRotate() {
        EasyPoster poster = new EasyPoster(500, 300);
        poster.addLineElement(Point.of(50, 80), Point.of(400, 80))
                .setBorderSize(3)
                .setColor(Color.RED)
                .setDashPattern(new float[]{15, 5, 3, 5});
        poster.addLineElement(Point.of(50, 130), Point.of(400, 130))
                .setBorderSize(3)
                .setColor(Color.BLUE)
                .setDashPattern(new float[]{8, 8});
        poster.addLineElement(Point.of(100, 180), Point.of(400, 180))
                .setBorderSize(3)
                .setColor(Color.ORANGE)
                .setRotate(10)
                .setLineStyle(LineStyle.DASH);
        poster.asFile("png", "output/new_feature_line_dash_rotate.png");
    }

    /**
     * 线段：透明度
     */
    @Test
    public void testLineAlpha() {
        EasyPoster poster = new EasyPoster(500, 300);
        poster.addLineElement(Point.of(50, 80), Point.of(400, 80))
                .setBorderSize(8)
                .setColor(Color.RED)
                .setAlpha(1.0f);
        poster.addLineElement(Point.of(50, 130), Point.of(400, 130))
                .setBorderSize(8)
                .setColor(Color.RED)
                .setAlpha(0.6f);
        poster.addLineElement(Point.of(50, 180), Point.of(400, 180))
                .setBorderSize(8)
                .setColor(Color.RED)
                .setAlpha(0.2f);
        poster.asFile("png", "output/new_feature_line_alpha.png");
    }

    // ==================== ImageElement ====================

    /**
     * 图片：形状裁剪（圆形/圆角矩形）
     */
    @Test
    public void testImageClip() throws Exception {
        EasyPoster poster = new EasyPoster(600, 300);
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("logo.png");
        BufferedImage image = ImageIO.read(inputStream);

        poster.addElement(new ImageElement(image, 120, 120)
                .setClipCircle()
                .setPosition(Point.of(50, 90)));
        poster.addElement(new ImageElement(image, 120, 120)
                .setClipRoundedRect(30)
                .setPosition(Point.of(240, 90)));
        poster.addElement(new ImageElement(image, 120, 120)
                .setPosition(Point.of(430, 90)));
        poster.asFile("png", "output/new_feature_image_clip.png");
    }

    /**
     * 图片：边框 + 渐变蒙层
     */
    @Test
    public void testImageBorderAndOverlay() throws Exception {
        EasyPoster poster = new EasyPoster(600, 300);
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("logo.png");
        BufferedImage image = ImageIO.read(inputStream);

        poster.addElement(new ImageElement(image, 150, 150)
                .setClipCircle()
                .setBorderSize(4)
                .setBorderColor(Color.RED)
                .setPosition(Point.of(80, 75)));
        poster.addElement(new ImageElement(image, 150, 150)
                .setBorderSize(4)
                .setBorderColor(Color.BLUE)
                .setOverlayGradient(Gradient.of(new String[]{"#FF0000", "#0000FF"}, GradientDirection.TOP_BOTTOM))
                .setPosition(Point.of(370, 75)));
        poster.asFile("png", "output/new_feature_image_border_overlay.png");
    }

    /**
     * 图片：旋转 + 阴影
     */
    @Test
    public void testImageRotateAndShadow() throws Exception {
        EasyPoster poster = new EasyPoster(600, 400);
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("logo.png");
        BufferedImage image = ImageIO.read(inputStream);

        poster.addElement(new ImageElement(image, 120, 120)
                .setRotate(15)
                .setShadow(Shadow.of(Color.GRAY, 5, 5, 8))
                .setPosition(Point.of(100, 140)));
        poster.addElement(new ImageElement(image, 120, 120)
                .setClipCircle()
                .setBorderSize(3)
                .setBorderColor(Color.ORANGE)
                .setShadow(Shadow.of(Color.BLUE, 6, 6, 0))
                .setPosition(Point.of(380, 140)));
        poster.asFile("png", "output/new_feature_image_rotate_shadow.png");
    }

    // ==================== 综合展示 ====================

    /**
     * 综合展示：全部新功能
     */
    @Test
    public void testAllFeatures() throws Exception {
        EasyPoster poster = new EasyPoster(800, 600);
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("logo.png");
        BufferedImage image = ImageIO.read(inputStream);

        // 背景
        poster.addRectangleElement(800, 600)
                .setGradient(Gradient.of(new String[]{"#1a1a2e", "#16213e", "#0f3460"}, GradientDirection.TOP_BOTTOM));

        // 标题
        poster.addTextElement("Easy Poster 新功能展示")
                .setFontSize(28)
                .setColor(Color.WHITE)
                .setPosition(RelativePosition.of(Direction.TOP_CENTER, Margin.of(20)));

        // 左上：圆形阴影+虚线边框
        poster.addCircleElement(60)
                .setColor(new Color(255, 107, 107))
                .setBorderSize(3)
                .setBorderColor(Color.WHITE)
                .setBorderStyle(LineStyle.DASH)
                .setShadow(Shadow.of(Color.BLACK, 4, 4, 6))
                .setPosition(Point.of(100, 100));

        // 右上：矩形独立圆角+径向渐变
        poster.addRectangleElement(140, 100)
                .setGradient(Gradient.of(new String[]{"#FF6B6B", "#4ECDC4", "#FFE66D"}, GradientDirection.TOP_BOTTOM).radial())
                .setCornerRadius(CornerRadius.of(40, 10, 40, 10))
                .setBorderSize(3)
                .setBorderColor(Color.WHITE)
                .setPosition(Point.of(550, 90));

        // 中左：图片圆形裁剪+边框
        poster.addElement(new ImageElement(image, 100, 100)
                .setClipCircle()
                .setBorderSize(3)
                .setBorderColor(Color.WHITE)
                .setShadow(Shadow.of(Color.BLACK, 4, 4, 6))
                .setPosition(Point.of(100, 220)));

        // 中右：折线箭头
        poster.addElement(new LineElement(Arrays.asList(
                Point.of(550, 250),
                Point.of(620, 200),
                Point.of(690, 280),
                Point.of(730, 220)
        )).setBorderSize(3).setColor(Color.WHITE).setArrow(ArrowDirection.END).setLineCap(LineCap.ROUND));

        // 下方：各种线段样式
        poster.addLineElement(Point.of(80, 380), Point.of(720, 380))
                .setBorderSize(2).setColor(Color.WHITE).setLineStyle(LineStyle.DASH);
        poster.addLineElement(Point.of(80, 410), Point.of(720, 410))
                .setBorderSize(2).setColor(Color.WHITE).setLineStyle(LineStyle.DOT);
        poster.addLineElement(Point.of(80, 440), Point.of(720, 440))
                .setBorderSize(2).setColor(Color.WHITE).setDashPattern(new float[]{15, 5, 3, 5});

        // 底部：旋转矩形+透明度
        poster.addRectangleElement(100, 60)
                .setColor(new Color(78, 205, 196, 180))
                .setRotate(-15)
                .setArc(10)
                .setPosition(Point.of(150, 490));
        poster.addRectangleElement(100, 60)
                .setColor(new Color(255, 230, 109, 180))
                .setRotate(10)
                .setArc(10)
                .setPosition(Point.of(350, 490));
        poster.addRectangleElement(100, 60)
                .setColor(new Color(255, 107, 107, 180))
                .setRotate(25)
                .setArc(10)
                .setPosition(Point.of(550, 490));

        poster.asFile("png", "output/new_feature_all.png");
    }
}