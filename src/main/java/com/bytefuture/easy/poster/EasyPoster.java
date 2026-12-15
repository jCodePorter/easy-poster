package com.bytefuture.easy.poster;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.basic.*;
import com.bytefuture.easy.poster.element.chart.BarChartElement;
import com.bytefuture.easy.poster.element.chart.FunnelChartElement;
import com.bytefuture.easy.poster.element.chart.LineChartElement;
import com.bytefuture.easy.poster.element.chart.PieChartElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.Config;
import com.bytefuture.easy.poster.options.PosterOptions;
import com.bytefuture.easy.poster.model.PosterContext;
import com.bytefuture.easy.poster.model.PosterListener;
import com.bytefuture.easy.poster.format.ImagePosterEncoder;
import com.bytefuture.easy.poster.format.OutputFormat;
import com.bytefuture.easy.poster.format.PdfPosterEncoder;
import com.bytefuture.easy.poster.format.PosterEncoder;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 画布
 *
 * @author biaoy
 * @since 2025/02/20
 */
public class EasyPoster {
    /**
     * 待绘制的元素集合
     */
    private final List<IElement> renderedElements = new ArrayList<>();

    /**
     * 海报宽度
     */
    private final int posterWidth;

    /**
     * 海报高度
     */
    private final int posterHeight;

    /**
     * 海报监听
     */
    @Setter
    private PosterListener posterListener;

    /**
     * 全局配置
     */
    @Getter
    private final Config config = new Config();

    /**
     * 画布配置
     */
    @Getter
    private final PosterOptions options;

    /**
     * EasyPoster构造方法
     *
     * @param posterWidth  宽
     * @param posterHeight 高
     */
    public EasyPoster(int posterWidth, int posterHeight) {
        this(PosterOptions.builder()
                .size(posterWidth, posterHeight)
                .build());
    }

    /**
     * EasyPoster构造方法
     *
     * @param backgroundImg 背景图
     */
    public EasyPoster(BufferedImage backgroundImg) {
        this(PosterOptions.builder()
                .size(backgroundImg.getWidth(), backgroundImg.getHeight())
                .build());
        addImageElement(backgroundImg);
    }

    /**
     * EasyPoster构造方法
     *
     * @param options 画布配置
     */
    public EasyPoster(PosterOptions options) {
        if (options == null) {
            throw new PosterException("options can not be null");
        }
        this.options = options;
        this.posterWidth = options.getWidth();
        this.posterHeight = options.getHeight();
    }

    /**
     * 添加元素
     */
    public void addElement(IElement element) {
        renderedElements.add(element);
    }

    /**
     * 获取已添加的元素
     *
     * @return 只读元素列表
     */
    public List<IElement> getElements() {
        return Collections.unmodifiableList(renderedElements);
    }

    /**
     * 添加文本
     *
     * @param text 文本
     */
    public TextElement addTextElement(String text) {
        TextElement textElement = new TextElement(text);
        renderedElements.add(textElement);
        return textElement;
    }

    /**
     * 添加图片
     *
     * @param input 输入的图片
     */
    public ImageElement addImageElement(BufferedImage input) {
        ImageElement textElement = new ImageElement(input);
        renderedElements.add(textElement);
        return textElement;
    }

    /**
     * 添加矩形
     *
     * @param width  宽度
     * @param height 高度
     */
    public RectangleElement addRectangleElement(int width, int height) {
        RectangleElement rectElement = new RectangleElement(width, height);
        renderedElements.add(rectElement);
        return rectElement;
    }

    /**
     * 添加圆形
     *
     * @param radius 半径
     */
    public CircleElement addCircleElement(int radius) {
        CircleElement circleElement = new CircleElement(radius);
        renderedElements.add(circleElement);
        return circleElement;
    }

    /**
     * 添加椭圆
     *
     * @param width  宽度
     * @param height 高度
     */
    public CircleElement addOvalElement(int width, int height) {
        CircleElement circleElement = new CircleElement(width, height);
        renderedElements.add(circleElement);
        return circleElement;
    }

    public LineElement addLineElement(Point start, Point end) {
        LineElement lineElement = new LineElement(start, end);
        renderedElements.add(lineElement);
        return lineElement;
    }

    public BarChartElement addBarChartElement(int width, int height) {
        BarChartElement barChartElement = new BarChartElement(width, height);
        renderedElements.add(barChartElement);
        return barChartElement;
    }

    public LineChartElement addLineChartElement(int width, int height) {
        LineChartElement lineChartElement = new LineChartElement(width, height);
        renderedElements.add(lineChartElement);
        return lineChartElement;
    }

    /**
     * 添加饼图元素。
     *
     * @param width  元素宽度
     * @param height 元素高度
     * @return 饼图元素
     */
    public PieChartElement addPieChartElement(int width, int height) {
        PieChartElement pieChartElement = new PieChartElement(width, height);
        renderedElements.add(pieChartElement);
        return pieChartElement;
    }

    /**
     * 创建漏斗图元素
     *
     * @param width  元素宽度
     * @param height 元素高度
     * @return 漏斗图元素
     */
    public FunnelChartElement addFunnelChartElement(int width, int height) {
        FunnelChartElement funnelChartElement = new FunnelChartElement(width, height);
        renderedElements.add(funnelChartElement);
        return funnelChartElement;
    }

    /**
     * 渲染图片，返回图片对象
     */
    private BufferedImage render() throws Exception {
        BufferedImage baseImg = new BufferedImage(posterWidth, posterHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = baseImg.createGraphics();
        try {
            // 抗锯齿
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            options.getBackground().paint(g, posterWidth, posterHeight);

            // 创建PosterContext
            PosterContext posterContext = buildPosterContext(g);

            // 循环绘制各元素
            for (IElement element : renderedElements) {
                element.render(posterContext, posterWidth, posterHeight);
            }
        } finally {
            g.dispose();
        }
        return baseImg;
    }

    private PosterContext buildPosterContext(Graphics2D g) {
        PosterContext posterContext = new PosterContext();
        posterContext.setConfig(config);
        posterContext.setEasyPoster(this);
        posterContext.setGraphics(g);
        return posterContext;
    }

    public void asFile(String format, String filePath) {
        OutputFormat outputFormat = OutputFormat.of(format);
        try (OutputStream output = new FileOutputStream(filePath)) {
            resolveEncoder(outputFormat).encode(renderImage(), options, output);
        } catch (Exception e) {
            throw new PosterException(e);
        }
    }

    public byte[] asBytes(String format) {
        OutputFormat outputFormat = OutputFormat.of(format);
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            resolveEncoder(outputFormat).encode(renderImage(), options, output);
            return output.toByteArray();
        } catch (Exception e) {
            throw new PosterException(e);
        }
    }

    /**
     * 渲染为图片对象
     *
     * @return 渲染结果
     */
    public BufferedImage asImage() {
        try {
            return renderImage();
        } catch (Exception e) {
            throw new PosterException(e);
        }
    }

    private BufferedImage renderImage() throws Exception {
        BufferedImage image = this.render();
        if (posterListener != null) {
            image = posterListener.beforeOut(image);
        }
        return image;
    }

    private PosterEncoder resolveEncoder(OutputFormat format) {
        if (format == OutputFormat.PDF) {
            return new PdfPosterEncoder();
        }
        return new ImagePosterEncoder(format);
    }
}
