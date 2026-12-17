package com.bytefuture.easy.poster.ui.basic.text;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.element.advance.ContainerElement;
import com.bytefuture.easy.poster.element.advance.FlexContainer;
import com.bytefuture.easy.poster.element.basic.CircleElement;
import com.bytefuture.easy.poster.element.basic.LineElement;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.style.LineBreakStrategy;
import com.bytefuture.easy.poster.element.basic.text.style.TextOverflow;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Direction;
import com.bytefuture.easy.poster.geometry.LocalAbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.BaseLine;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.FlexDirection;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.GradientDirection;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.Shadow;
import com.bytefuture.easy.poster.model.TextAlign;
import com.bytefuture.easy.poster.model.TextSpan;
import com.bytefuture.easy.poster.model.VerticalAlign;
import com.bytefuture.easy.poster.options.Backgrounds;
import com.bytefuture.easy.poster.options.PosterOptions;
import org.junit.Test;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 0.4.1 文本增强复杂 UI 效果样张输出测试
 * 覆盖自动适配、固定文本框、垂直对齐、高度溢出、描边阴影、渐变、富文本、竖排特效与断行策略组合
 *
 * @author biaoy
 * @since 0.4.1
 */
public class ComplexTextUiEffectOutputTest {

    /**
     * 设计大会主视觉海报效果样张
     */
    @Test
    public void testSummitPosterEffectOutput() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(750, 1000)
                .background(Backgrounds.gradient(Gradient.of(
                        new String[]{"#0B1020", "#1E1B4B", "#312E81"},
                        GradientDirection.TOP_LEFT_RIGHT_BOTTOM)))
                .build());

        poster.addElement(new CircleElement(380, 380)
                .setColor(Color.decode("#6366F1"))
                .setAlpha(0.22F)
                .setPosition(AbsolutePosition.of(Point.of(430, -120)))
                .setZIndex(-1));
        poster.addElement(new CircleElement(260, 260)
                .setColor(Color.decode("#F472B6"))
                .setAlpha(0.14F)
                .setPosition(AbsolutePosition.of(Point.of(560, 220)))
                .setZIndex(-1));
        poster.addElement(new RectangleElement(280, 280)
                .setColor(Color.decode("#22D3EE"))
                .setAlpha(0.10F)
                .setCornerRadius(CornerRadius.of(64))
                .setRotate(24)
                .setPosition(AbsolutePosition.of(Point.of(480, 620)))
                .setZIndex(-1));
        poster.addElement(new CircleElement(220, 220)
                .setColor(new Color(0, 0, 0, 0))
                .setBorderSize(2)
                .setBorderColor(new Color(147, 197, 253, 90))
                .setPosition(AbsolutePosition.of(Point.of(-80, 430)))
                .setZIndex(-1));

        ContainerElement<?> badge = ContainerElement.of(236, 38)
                .setCornerRadius(19)
                .setGradient(Gradient.of(new String[]{"#22D3EE", "#6366F1"},
                        GradientDirection.LEFT_RIGHT))
                .setPosition(AbsolutePosition.of(Point.of(56, 54)));
        badge.addChild(boxedText("0.4.1 文本增强 · DESIGN 2026", 11, "#FFFFFF", true,
                236, 38, TextAlign.CENTER, VerticalAlign.CENTER).setLetterSpacing(1));
        poster.addElement(badge);

        poster.addElement(new TextElement("设计无界")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 156))
                .setFontSize(156)
                .setAutoFitText(630, 196, 56)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setTextAlign(TextAlign.LEFT)
                .setGradient(Gradient.of(new String[]{"#FDE68A", "#FB7185", "#A5B4FC"},
                        GradientDirection.LEFT_RIGHT))
                .setTextStroke("#FFFFFF", 3)
                .setShadow(Shadow.of("#000000", 8, 10, 14))
                .setPosition(AbsolutePosition.of(Point.of(56, 150))));

        poster.addElement(TextElement.of(
                        TextSpan.of("让每一张海报").setColor(Color.decode("#F8FAFC"))
                                .setFontSize(30).setFontStyle(Font.BOLD),
                        TextSpan.of(" 都拥有文字表现力").setColor(Color.decode("#FBBF24"))
                                .setFontSize(30).setFontStyle(Font.BOLD),
                        TextSpan.of("\n从自动适配、断行优化到描边阴影，0.4.1 让文字成为真正的主视觉。固定文本框、垂直对齐与高度溢出，让每一段文案都精确落在设计网格之中，并保持清晰稳定的阅读节奏与层次。")
                                .setColor(Color.decode("#CBD5E1")).setFontSize(15))
                .setFont(new Font(Font.DIALOG, Font.BOLD, 30))
                .setFontSize(30)
                .setWidth(630)
                .setHeight(142)
                .setLineHeight(42)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setMaxLines(3)
                .setTextOverflow(TextOverflow.ELLIPSIS)
                .setPosition(AbsolutePosition.of(Point.of(56, 360))));

        poster.addElement(new LineElement(Point.of(56, 536), Point.of(686, 536))
                .setBorderSize(1)
                .setColor(new Color(148, 163, 184, 90)));

        FlexContainer info = FlexContainer.of(630, 132)
                .setGap(15)
                .setAlignItems(ItemAlign.CENTER)
                .setPosition(AbsolutePosition.of(Point.of(56, 558)));
        info.addChild(infoTile("DATE", "2026.12.18\n14:00"));
        info.addChild(infoTile("VENUE", "上海 · 滨江\n艺术中心"));
        info.addChild(infoTile("EDITION", "TEXT SYSTEM\n0.4.1"));
        poster.addElement(info);

        ContainerElement<?> insight = ContainerElement.of(630, 128)
                .setCornerRadius(22)
                .setColor(new Color(255, 255, 255, 16))
                .setBorderSize(1)
                .setBorderColor(new Color(255, 255, 255, 42))
                .setPosition(AbsolutePosition.of(Point.of(56, 716)));
        insight.addChild(label("TYPOGRAPHY INSIGHT · KNUTH-PLASS", 10, "#FBBF24", true)
                .setLetterSpacing(1)
                .setPosition(LocalAbsolutePosition.of(Point.of(24, 14))));
        insight.addChild(new TextElement("排版不是装饰，而是信息的秩序：让标题有重量、让正文有呼吸、让每一行都在合适的宽度里自然断开。Knuth-Plass 断行在窄栏中主动避开行首标点，让复杂文案依旧保持优雅、稳定且可预期的阅读体验，同时兼顾段落节奏与阅读舒适度。")
                .setFontSize(16)
                .setColor(Color.decode("#E2E8F0"))
                .setWidth(560)
                .setHeight(82)
                .setLineHeight(27)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setMaxLines(3)
                .setTextOverflow(TextOverflow.ELLIPSIS)
                .setLineBreakStrategy(LineBreakStrategy.KNUTH_PLASS)
                .setPosition(LocalAbsolutePosition.of(Point.of(24, 36))));
        insight.addChild(new RectangleElement(4, 82)
                .setColor(Color.decode("#FBBF24"))
                .setCornerRadius(CornerRadius.of(2))
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 24))));
        poster.addElement(insight);

        poster.addElement(new TextElement("TEXT SYSTEM 0.4.1")
                .vertical()
                .setFont(new Font(Font.DIALOG, Font.BOLD, 20))
                .setFontSize(20)
                .setColor(Color.decode("#E0E7FF"))
                .setTextStroke("#6366F1", 2)
                .setShadow(Shadow.of("#00000099", 4, 5, 6))
                .setBaseLine(BaseLine.TOP)
                .setPosition(AbsolutePosition.of(Point.of(704, 160))));

        poster.addElement(label("EASY POSTER 0.4.1  ·  TEXT ENHANCEMENT", 11, "#64748B", false)
                .setLetterSpacing(1)
                .setPosition(AbsolutePosition.of(Point.of(56, 920))));
        poster.addElement(label("2026.12", 11, "#64748B", false)
                .setLetterSpacing(2)
                .setPosition(AbsolutePosition.of(Point.of(686, 920), Direction.TOP_RIGHT)));

        BufferedImage image = poster.asImage();
        Color corner = new Color(image.getRGB(5, 5));
        assertTrue(corner.getBlue() > corner.getRed());
        assertTrue(corner.getBlue() < 100);
        assertTrue("title gradient and outline pixels should render",
                countPixels(image, 56, 150, 686, 346, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 150 || g > 150 || b > 190;
                    }
                }) > 2000);
        assertTrue("subtitle rich text should render",
                countPixels(image, 56, 360, 686, 502, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 170 || g > 170 || b > 190;
                    }
                }) > 800);
        assertTrue("info tiles should render",
                countPixels(image, 56, 558, 686, 690, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 100 || g > 100 || b > 130;
                    }
                }) > 800);
        assertTrue("insight paragraph should render",
                countPixels(image, 80, 752, 686, 834, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 150 || g > 150 || b > 190;
                    }
                }) > 300);
        assertTrue("vertical slogan should render",
                countPixels(image, 694, 150, 742, 520, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 120 || g > 120 || b > 160;
                    }
                }) > 200);
        assertOutput(poster, "output/0.4.1/text/complex_text_summit_poster.png");
    }

    /**
     * 黑金会员卡效果样张
     */
    @Test
    public void testBlackGoldMemberCardEffectOutput() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(760, 480)
                .background(Backgrounds.solid(Color.decode("#EFE8DB")))
                .build());

        ContainerElement<?> card = ContainerElement.of(680, 384)
                .setCornerRadius(30)
                .setClipContent(true)
                .setGradient(Gradient.of(new String[]{"#111827", "#1F2937", "#0B1020"},
                        GradientDirection.TOP_LEFT_RIGHT_BOTTOM))
                .setBorderSize(1)
                .setBorderColor(new Color(212, 175, 55, 140))
                .setShadow(Shadow.of(new Color(15, 23, 42, 110), 0, 18, 30))
                .setPosition(AbsolutePosition.of(Point.of(40, 48)));

        card.addChild(new CircleElement(300, 300)
                .setColor(Color.decode("#D4AF37"))
                .setAlpha(0.10F)
                .setZIndex(-1)
                .setPosition(LocalAbsolutePosition.of(Point.of(430, -120))));
        card.addChild(new CircleElement(180, 180)
                .setColor(Color.decode("#FDE68A"))
                .setAlpha(0.08F)
                .setZIndex(-1)
                .setPosition(LocalAbsolutePosition.of(Point.of(540, 200))));
        card.addChild(new RectangleElement(180, 180)
                .setColor(Color.decode("#D4AF37"))
                .setAlpha(0.07F)
                .setCornerRadius(CornerRadius.of(40))
                .setRotate(28)
                .setZIndex(-1)
                .setPosition(LocalAbsolutePosition.of(Point.of(500, -20))));
        card.addChild(new TextElement("07")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 170))
                .setFontSize(170)
                .setColor(new Color(212, 175, 55, 28))
                .setZIndex(-1)
                .setPosition(LocalAbsolutePosition.of(Point.of(475, 120))));

        FlexContainer brand = FlexContainer.of(290, 52)
                .setDirection(FlexDirection.COLUMN)
                .setGap(4)
                .setAlignItems(ItemAlign.START)
                .setPosition(LocalAbsolutePosition.of(Point.of(28, 26)));
        brand.addChild(label("AURORA", 18, "#F5D08A", true).setLetterSpacing(4));
        brand.addChild(label("PRIVATE MEMBERSHIP", 10, "#9CA3AF", false).setLetterSpacing(2));
        card.addChild(brand);

        ContainerElement<?> tierBadge = ContainerElement.of(136, 38)
                .setCornerRadius(19)
                .setGradient(Gradient.of(new String[]{"#FDE68A", "#D97706"},
                        GradientDirection.LEFT_RIGHT))
                .setPosition(LocalAbsolutePosition.of(Point.of(516, 28)));
        tierBadge.addChild(boxedText("GOLD · VII", 12, "#3B2F0B", true,
                136, 38, TextAlign.CENTER, VerticalAlign.CENTER).setLetterSpacing(1));
        card.addChild(tierBadge);

        card.addChild(new LineElement(Point.of(28, 92), Point.of(652, 92))
                .setBorderSize(1)
                .setColor(new Color(212, 175, 55, 70))
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 0))));

        card.addChild(TextElement.of(
                        TextSpan.of("林小满").setColor(Color.decode("#FFFFFF"))
                                .setFontSize(30).setFontStyle(Font.BOLD),
                        TextSpan.of("   CHIEF DESIGN OFFICER").setColor(Color.decode("#F5D08A"))
                                .setFontSize(12).setLetterSpacing(1))
                .setFont(new Font(Font.DIALOG, Font.BOLD, 30))
                .setFontSize(30)
                .setWidth(470)
                .setHeight(54)
                .setLineHeight(40)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setPosition(LocalAbsolutePosition.of(Point.of(28, 110))));

        card.addChild(label("MEMBER NO.", 10, "#A8A29E", true)
                .setLetterSpacing(2)
                .setPosition(LocalAbsolutePosition.of(Point.of(28, 172))));
        card.addChild(label("VALID THRU 12/26", 10, "#D4AF37", true)
                .setLetterSpacing(1)
                .setPosition(LocalAbsolutePosition.of(Point.of(652, 172), Direction.TOP_RIGHT)));
        card.addChild(new TextElement("8820  1947  3306")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 54))
                .setFontSize(54)
                .setAutoFitText(470, 64, 30)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setTextAlign(TextAlign.LEFT)
                .setGradient(Gradient.of(new String[]{"#FFF3C4", "#E3B341"},
                        GradientDirection.LEFT_RIGHT))
                .setShadow(Shadow.of("#00000099", 3, 4, 5))
                .setPosition(LocalAbsolutePosition.of(Point.of(28, 192))));

        FlexContainer benefits = FlexContainer.of(624, 58)
                .setGap(15)
                .setAlignItems(ItemAlign.CENTER)
                .setPosition(LocalAbsolutePosition.of(Point.of(28, 276)));
        benefits.addChild(benefitChip("24H 私人礼宾"));
        benefits.addChild(benefitChip("全球机场贵宾厅"));
        benefits.addChild(benefitChip("专属艺术顾问"));
        card.addChild(benefits);

        card.addChild(new LineElement(Point.of(28, 350), Point.of(652, 350))
                .setBorderSize(1)
                .setColor(new Color(212, 175, 55, 50))
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 0))));
        card.addChild(new TextElement("权益有效期至 2026.12.31 · 本卡仅限本人使用 · 最终解释权归 AURORA 会员中心所有 · 请在使用前出示实体卡或电子卡")
                .setFontSize(11)
                .setColor(Color.decode("#A8A29E"))
                .setWidth(520)
                .setHeight(24)
                .setLineHeight(22)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setMaxLines(1)
                .setTextOverflow(TextOverflow.ELLIPSIS)
                .setPosition(LocalAbsolutePosition.of(Point.of(28, 358))));
        card.addChild(label("EST. 2026", 10, "#D4AF37", true)
                .setLetterSpacing(2)
                .setPosition(LocalAbsolutePosition.of(Point.of(652, 362), Direction.TOP_RIGHT)));

        poster.addElement(card);

        BufferedImage image = poster.asImage();
        assertEquals(Color.decode("#EFE8DB").getRGB(), image.getRGB(10, 10));
        Color cardPixel = new Color(image.getRGB(60, 100));
        assertTrue("card background should be dark", cardPixel.getRed() < 70
                && cardPixel.getGreen() < 70 && cardPixel.getBlue() < 90);
        assertTrue("gold tier badge should render warm pixels",
                countPixels(image, 556, 76, 692, 114, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 180 && g > 110 && r > b + 50;
                    }
                }) > 500);
        assertTrue("member number gradient should render",
                countPixels(image, 68, 240, 540, 304, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 180 && g > 140 && b < 170;
                    }
                }) > 400);
        assertTrue("rich name span should render",
                countPixels(image, 68, 158, 520, 212, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 160 || g > 160;
                    }
                }) > 300);
        assertTrue("benefit chips should render",
                countPixels(image, 68, 324, 692, 382, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 150 || g > 150 || b > 160;
                    }
                }) > 300);
        assertOutput(poster, "output/0.4.1/text/complex_text_blackgold_member.png");
    }

    /**
     * 运营周报看板效果样张
     */
    @Test
    public void testWeeklyDashboardEffectOutput() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(760, 570)
                .background(Backgrounds.gradient(Gradient.of(
                        new String[]{"#F0F9FF", "#EEF2FF"}, GradientDirection.TOP_BOTTOM)))
                .build());

        ContainerElement<?> reportPill = ContainerElement.of(174, 28)
                .setCornerRadius(14)
                .setGradient(Gradient.of(new String[]{"#6366F1", "#8B5CF6"},
                        GradientDirection.LEFT_RIGHT))
                .setPosition(AbsolutePosition.of(Point.of(36, 30)));
        reportPill.addChild(boxedText("WEEKLY REPORT · W44", 10, "#FFFFFF", true,
                174, 28, TextAlign.CENTER, VerticalAlign.CENTER).setLetterSpacing(1));
        poster.addElement(reportPill);

        poster.addElement(new TextElement("内容运营周报")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 34))
                .setFontSize(34)
                .setGradient(Gradient.of(new String[]{"#1D4ED8", "#7C3AED"},
                        GradientDirection.LEFT_RIGHT))
                .setTextStroke("#FFFFFF", 3)
                .setShadow(Shadow.of("#1E3A8A44", 3, 4, 4))
                .setBaseLine(BaseLine.TOP)
                .setPosition(AbsolutePosition.of(Point.of(36, 66))));

        ContainerElement<?> updatePill = ContainerElement.of(142, 32)
                .setCornerRadius(16)
                .setColor(Color.WHITE)
                .setBorderSize(1)
                .setBorderColor(Color.decode("#E2E8F0"))
                .setPosition(AbsolutePosition.of(Point.of(582, 36)));
        updatePill.addChild(boxedText("更新于 12:30", 11, "#475569", true,
                142, 32, TextAlign.CENTER, VerticalAlign.CENTER));
        poster.addElement(updatePill);

        ContainerElement<?> kpiCard = ContainerElement.of(360, 176)
                .setColor(Color.WHITE)
                .setCornerRadius(20)
                .setBorderSize(1)
                .setBorderColor(Color.decode("#E2E8F0"))
                .setShadow(Shadow.of(new Color(15, 23, 42, 24), 0, 6, 16))
                .setPosition(AbsolutePosition.of(Point.of(36, 118)));
        kpiCard.addChild(label("本周内容转化率", 13, "#64748B", false)
                .setPosition(LocalAbsolutePosition.of(Point.of(22, 18))));
        kpiCard.addChild(new TextElement("98.6%")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 82))
                .setFontSize(82)
                .setAutoFitText(300, 82, 36)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setTextAlign(TextAlign.LEFT)
                .setGradient(Gradient.of(new String[]{"#2563EB", "#06B6D4"},
                        GradientDirection.LEFT_RIGHT))
                .setShadow(Shadow.of("#0EA5E955", 3, 4, 5))
                .setPosition(LocalAbsolutePosition.of(Point.of(20, 42))));
        kpiCard.addChild(TextElement.of(
                        TextSpan.of("▲ 12.8%").setColor(Color.decode("#059669"))
                                .setFontSize(14).setFontStyle(Font.BOLD),
                        TextSpan.of("  较上周 · 超额完成目标").setColor(Color.decode("#64748B"))
                                .setFontSize(12))
                .setFont(new Font(Font.DIALOG, Font.BOLD, 14))
                .setFontSize(14)
                .setWidth(304)
                .setHeight(24)
                .setLineHeight(22)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setPosition(LocalAbsolutePosition.of(Point.of(22, 138))));
        poster.addElement(kpiCard);

        ContainerElement<?> insightCard = ContainerElement.of(312, 176)
                .setCornerRadius(20)
                .setGradient(Gradient.of(new String[]{"#EEF2FF", "#F5F3FF"},
                        GradientDirection.LEFT_RIGHT))
                .setBorderSize(1)
                .setBorderColor(Color.decode("#DBEAFE"))
                .setPosition(AbsolutePosition.of(Point.of(412, 118)));
        insightCard.addChild(label("TYPOGRAPHY INSIGHT · KNUTH-PLASS", 9, "#6366F1", true)
                .setLetterSpacing(1)
                .setPosition(LocalAbsolutePosition.of(Point.of(20, 16))));
        insightCard.addChild(new TextElement("本周内容阅读完成率持续提升，短图文与数据卡片表现突出；优化标题句式与段落节奏后，平均停留时长增加 18 秒。建议继续围绕用户关心的核心问题组织信息，并减少首屏冗余修饰，让重点结论更早出现。")
                .setFontSize(13)
                .setColor(Color.decode("#334155"))
                .setWidth(272)
                .setHeight(118)
                .setLineHeight(24)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.TOP)
                .setMaxLines(4)
                .setTextOverflow(TextOverflow.ELLIPSIS)
                .setLineBreakStrategy(LineBreakStrategy.KNUTH_PLASS)
                .setPosition(LocalAbsolutePosition.of(Point.of(20, 40))));
        poster.addElement(insightCard);

        FlexContainer metrics = FlexContainer.of(688, 112)
                .setGap(16)
                .setAlignItems(ItemAlign.CENTER)
                .setPosition(AbsolutePosition.of(Point.of(36, 310)));
        metrics.addChild(metricCard("阅读量", "128.6K", "▲ 18.4%", "#059669"));
        metrics.addChild(metricCard("分享率", "6.4%", "▲ 0.8%", "#2563EB"));
        metrics.addChild(metricCard("新增订阅", "2,846", "▲ 9.2%", "#0F766E"));
        poster.addElement(metrics);

        ContainerElement<?> trendStrip = ContainerElement.of(688, 86)
                .setCornerRadius(18)
                .setClipContent(true)
                .setGradient(Gradient.of(new String[]{"#0F172A", "#1E293B"},
                        GradientDirection.LEFT_RIGHT))
                .setPosition(AbsolutePosition.of(Point.of(36, 438)));
        trendStrip.addChild(new CircleElement(140, 140)
                .setColor(Color.decode("#6366F1"))
                .setAlpha(0.18F)
                .setZIndex(-1)
                .setPosition(LocalAbsolutePosition.of(Point.of(560, -60))));
        trendStrip.addChild(label("本周热门主题", 12, "#A5B4FC", true)
                .setLetterSpacing(1)
                .setPosition(LocalAbsolutePosition.of(Point.of(22, 14))));
        trendStrip.addChild(new TextElement("AI 设计工具 · 效率指南 · 年度总结")
                .setFontSize(20)
                .setFontStyle(Font.BOLD)
                .setColor(Color.decode("#F8FAFC"))
                .setWidth(440)
                .setHeight(34)
                .setLineHeight(32)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setPosition(LocalAbsolutePosition.of(Point.of(22, 38))));
        ContainerElement<?> topBadge = ContainerElement.of(86, 34)
                .setCornerRadius(10)
                .setGradient(Gradient.of(new String[]{"#F97316", "#EC4899"},
                        GradientDirection.LEFT_RIGHT))
                .setRotate(-6)
                .setPosition(LocalAbsolutePosition.of(Point.of(580, 24)));
        topBadge.addChild(boxedText("TOP 3", 12, "#FFFFFF", true,
                86, 34, TextAlign.CENTER, VerticalAlign.CENTER).setLetterSpacing(1));
        trendStrip.addChild(topBadge);
        poster.addElement(trendStrip);

        poster.addElement(label("EASY POSTER 0.4.1  ·  AUTO-FIT / VERTICAL ALIGN / LINE BREAK", 10, "#94A3B8", false)
                .setLetterSpacing(1)
                .setPosition(AbsolutePosition.of(Point.of(36, 544))));
        poster.addElement(label("W44 · 2026", 10, "#94A3B8", false)
                .setLetterSpacing(2)
                .setPosition(AbsolutePosition.of(Point.of(724, 544), Direction.TOP_RIGHT)));

        BufferedImage image = poster.asImage();
        Color background = new Color(image.getRGB(5, 5));
        assertTrue(background.getBlue() > 240 && background.getRed() > 220);
        assertEquals(Color.WHITE.getRGB(), image.getRGB(376, 278));
        assertTrue("KPI gradient number should render",
                countPixels(image, 56, 160, 356, 242, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r < 130 && b > 150;
                    }
                }) > 400);
        assertTrue("insight paragraph should render",
                countPixels(image, 432, 158, 704, 278, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r < 120 && g < 130 && b < 160;
                    }
                }) > 300);
        Color darkStrip = new Color(image.getRGB(50, 505));
        assertTrue(darkStrip.getRed() < 60 && darkStrip.getBlue() < 90);
        assertTrue("rotated badge should render warm pixels",
                countPixels(image, 610, 450, 708, 522, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 180 && r > b + 30;
                    }
                }) > 200);
        assertOutput(poster, "output/0.4.1/text/complex_text_weekly_dashboard.png");
    }

    /**
     * 优惠券票样效果样张
     */
    @Test
    public void testCouponTicketEffectOutput() {
        String backgroundColor = "#FFF1F2";
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(720, 380)
                .background(Backgrounds.solid(Color.decode(backgroundColor)))
                .build());

        poster.addElement(new CircleElement(180, 180)
                .setColor(Color.decode("#FFE4E6"))
                .setAlpha(0.8F)
                .setPosition(AbsolutePosition.of(Point.of(600, -70)))
                .setZIndex(-1));
        poster.addElement(new CircleElement(120, 120)
                .setColor(Color.decode("#FECDD3"))
                .setAlpha(0.5F)
                .setPosition(AbsolutePosition.of(Point.of(-50, 280)))
                .setZIndex(-1));

        ContainerElement<?> ticket = ContainerElement.of(656, 300)
                .setCornerRadius(24)
                .setClipContent(true)
                .setGradient(Gradient.of(new String[]{"#FFFFFF", "#FFF7ED"},
                        GradientDirection.LEFT_RIGHT))
                .setShadow(Shadow.of(new Color(190, 18, 60, 50), 0, 16, 28))
                .setPosition(AbsolutePosition.of(Point.of(32, 40)));

        ContainerElement<?> stub = ContainerElement.of(200, 300)
                .setGradient(Gradient.of(new String[]{"#FFE4E6", "#FECDD3"},
                        GradientDirection.TOP_BOTTOM))
                .setPosition(LocalAbsolutePosition.of(Point.of(456, 0)));
        stub.addChild(boxedText("ADMIT ONE", 10, "#9F1239", true,
                200, 24, TextAlign.CENTER, VerticalAlign.CENTER).setLetterSpacing(2)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 32))));
        stub.addChild(new TextElement("COUPON")
                .vertical()
                .setFont(new Font(Font.DIALOG, Font.BOLD, 21))
                .setFontSize(21)
                .setColor(Color.decode("#881337"))
                .setTextStroke("#FFFFFF", 3)
                .setShadow(Shadow.of("#E11D4866", 4, 5, 5))
                .setPosition(LocalAbsolutePosition.of(Point.of(88, 56))));
        int barX = 36;
        for (int i = 0; i < 26; i++) {
            int barWidth = (i % 5 == 0 || i % 7 == 0) ? 4 : 2;
            stub.addChild(new RectangleElement(barWidth, 26)
                    .setColor(Color.decode("#881337"))
                    .setPosition(LocalAbsolutePosition.of(Point.of(barX, 240))));
            barX += barWidth + 2 + (i % 3 == 0 ? 1 : 0);
        }
        stub.addChild(boxedText("NO. 0412 · 2026", 9, "#9F1239", true,
                200, 16, TextAlign.CENTER, VerticalAlign.CENTER).setLetterSpacing(2)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 270))));
        ticket.addChild(stub);

        ContainerElement<?> newPill = ContainerElement.of(156, 28)
                .setCornerRadius(14)
                .setGradient(Gradient.of(new String[]{"#F43F5E", "#FB923C"},
                        GradientDirection.LEFT_RIGHT))
                .setPosition(LocalAbsolutePosition.of(Point.of(26, 24)));
        newPill.addChild(boxedText("NEW USER · 0.4.1", 11, "#FFFFFF", true,
                156, 28, TextAlign.CENTER, VerticalAlign.CENTER).setLetterSpacing(1));
        ticket.addChild(newPill);

        ContainerElement<?> stamp = ContainerElement.of(118, 44);
        stamp.setCornerRadius(8)
                .setColor(new Color(225, 29, 72, 14))
                .setBorderSize(2)
                .setBorderColor(Color.decode("#E11D48"))
                .setRotate(-8)
                .setPosition(LocalAbsolutePosition.of(Point.of(316, 22)));
        stamp.addChild(boxedText("LIMITED", 13, "#E11D48", true,
                118, 44, TextAlign.CENTER, VerticalAlign.CENTER).setLetterSpacing(2));
        ticket.addChild(stamp);

        ticket.addChild(new TextElement("新客专享满减券")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 24))
                .setFontSize(24)
                .setColor(Color.decode("#881337"))
                .setWidth(380)
                .setHeight(40)
                .setLineHeight(36)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setPosition(LocalAbsolutePosition.of(Point.of(26, 66))));
        ticket.addChild(new TextElement("¥120")
                .setFont(new Font(Font.DIALOG, Font.BOLD, 88))
                .setFontSize(88)
                .setAutoFitText(300, 86, 40)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setTextAlign(TextAlign.LEFT)
                .setGradient(Gradient.of(new String[]{"#BE123C", "#F97316"},
                        GradientDirection.LEFT_RIGHT))
                .setTextStroke("#FFFFFF", 4)
                .setShadow(Shadow.of("#7F1D1D5A", 4, 5, 6))
                .setPosition(LocalAbsolutePosition.of(Point.of(26, 104))));
        ticket.addChild(new TextElement("满 599 元可用 · 有效期至 2026.12.31")
                .setFontSize(13)
                .setColor(Color.decode("#9F1239"))
                .setWidth(400)
                .setHeight(26)
                .setLineHeight(24)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setPosition(LocalAbsolutePosition.of(Point.of(26, 196))));

        ticket.addChild(new LineElement(Point.of(26, 230), Point.of(430, 230))
                .setBorderSize(1)
                .setDashPattern(new float[]{4F, 4F})
                .setColor(new Color(251, 113, 133, 130))
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 0))));

        ContainerElement<?> actionButton = ContainerElement.of(154, 40)
                .setCornerRadius(20)
                .setGradient(Gradient.of(new String[]{"#F43F5E", "#FB923C"},
                        GradientDirection.LEFT_RIGHT))
                .setShadow(Shadow.of(new Color(244, 63, 94, 60), 0, 4, 8))
                .setPosition(LocalAbsolutePosition.of(Point.of(26, 248)));
        actionButton.addChild(boxedText("立即领取", 14, "#FFFFFF", true,
                154, 40, TextAlign.CENTER, VerticalAlign.CENTER));
        ticket.addChild(actionButton);

        ticket.addChild(new TextElement("优惠券仅限首单使用，不可与其他活动叠加，具体规则以结算页展示为准，逾期自动失效。每笔订单限用一张，不找零、不兑现，详情请咨询客服。")
                .setFontSize(11)
                .setColor(Color.decode("#9CA3AF"))
                .setWidth(236)
                .setHeight(40)
                .setLineHeight(16)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setMaxLines(2)
                .setTextOverflow(TextOverflow.ELLIPSIS)
                .setPosition(LocalAbsolutePosition.of(Point.of(194, 248))));

        ticket.addChild(new LineElement(Point.of(456, 18), Point.of(456, 282))
                .setBorderSize(2)
                .setDashPattern(new float[]{6F, 6F})
                .setColor(new Color(190, 18, 60, 80))
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 0))));
        poster.addElement(ticket);

        poster.addElement(new CircleElement(20, 20)
                .setColor(Color.decode(backgroundColor))
                .setPosition(AbsolutePosition.of(Point.of(478, 30)))
                .setZIndex(10));
        poster.addElement(new CircleElement(20, 20)
                .setColor(Color.decode(backgroundColor))
                .setPosition(AbsolutePosition.of(Point.of(478, 330)))
                .setZIndex(10));

        BufferedImage image = poster.asImage();
        assertEquals(Color.decode(backgroundColor).getRGB(), image.getRGB(5, 5));
        assertEquals("top notch should reveal background",
                Color.decode(backgroundColor).getRGB(), image.getRGB(488, 40));
        assertEquals("bottom notch should reveal background",
                Color.decode(backgroundColor).getRGB(), image.getRGB(488, 340));
        Color stubPixel = new Color(image.getRGB(640, 180));
        assertTrue("stub should keep warm pink background",
                stubPixel.getRed() > 220 && stubPixel.getGreen() < 230);
        assertTrue("price gradient and stroke should render",
                countPixels(image, 58, 144, 358, 230, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 160 && r > b + 40;
                    }
                }) > 400);
        assertTrue("vertical coupon text should render",
                countPixels(image, 558, 104, 636, 280, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 90 && g < 90 && b < 120;
                    }
                }) > 150);
        assertTrue("action button should render",
                countPixels(image, 58, 288, 212, 328, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r > 180 && r > b + 50;
                    }
                }) > 500);
        assertTrue("terms text should render",
                countPixels(image, 226, 288, 462, 328, new ColorPredicate() {
                    @Override
                    public boolean test(int r, int g, int b) {
                        return r < 205 && g < 205 && b < 205;
                    }
                }) > 150);
        assertOutput(poster, "output/0.4.1/text/complex_text_coupon_ticket.png");
    }

    /**
     * 创建带默认基线定位的文本元素
     *
     * @param content  文本内容
     * @param fontSize 字体大小
     * @param colorHex 颜色十六进制值
     * @param bold     是否加粗
     * @return 文本元素
     */
    private TextElement label(String content, int fontSize, String colorHex, boolean bold) {
        TextElement text = new TextElement(content)
                .setFontSize(fontSize)
                .setColor(Color.decode(colorHex))
                .setBaseLine(BaseLine.TOP);
        if (bold) {
            text.setFontStyle(Font.BOLD);
        }
        return text;
    }

    /**
     * 创建固定文本框内居中对齐的文本元素
     *
     * @param content  文本内容
     * @param fontSize 字体大小
     * @param colorHex 颜色十六进制值
     * @param bold     是否加粗
     * @param width    文本框宽度
     * @param height   文本框高度
     * @param hAlign   水平对齐方式
     * @param vAlign   垂直对齐方式
     * @return 文本元素
     */
    private TextElement boxedText(String content, int fontSize, String colorHex, boolean bold,
                                  int width, int height, TextAlign hAlign, VerticalAlign vAlign) {
        return label(content, fontSize, colorHex, bold)
                .setWidth(width)
                .setHeight(height)
                .setTextAlign(hAlign)
                .setVerticalAlign(vAlign);
    }

    /**
     * 创建大会信息卡片
     *
     * @param tag   字段标题
     * @param value 字段值
     * @return 信息卡片容器
     */
    private ContainerElement<?> infoTile(String tag, String value) {
        ContainerElement<?> tile = ContainerElement.of(200, 132)
                .setCornerRadius(18)
                .setColor(new Color(255, 255, 255, 18))
                .setBorderSize(1)
                .setBorderColor(new Color(255, 255, 255, 45));
        tile.addChild(label(tag, 10, "#93C5FD", true)
                .setLetterSpacing(1)
                .setPosition(LocalAbsolutePosition.of(Point.of(18, 16))));
        tile.addChild(new TextElement(value)
                .setFontSize(18)
                .setFontStyle(Font.BOLD)
                .setColor(Color.WHITE)
                .setWidth(164)
                .setHeight(64)
                .setLineHeight(26)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setPosition(LocalAbsolutePosition.of(Point.of(18, 44))));
        return tile;
    }

    /**
     * 创建会员权益标签
     *
     * @param text 权益文本
     * @return 权益标签容器
     */
    private ContainerElement<?> benefitChip(String text) {
        ContainerElement<?> chip = ContainerElement.of(198, 58)
                .setCornerRadius(12)
                .setColor(new Color(255, 255, 255, 16))
                .setBorderSize(1)
                .setBorderColor(new Color(212, 175, 55, 60));
        chip.addChild(boxedText(text, 12, "#F5F5F4", true,
                198, 58, TextAlign.CENTER, VerticalAlign.CENTER));
        return chip;
    }

    /**
     * 创建周报指标卡
     *
     * @param title       指标名称
     * @param value       指标值
     * @param delta       环比变化
     * @param deltaColor  变化颜色
     * @return 指标卡容器
     */
    private ContainerElement<?> metricCard(String title, String value, String delta, String deltaColor) {
        ContainerElement<?> card = ContainerElement.of(218, 112)
                .setColor(Color.WHITE)
                .setCornerRadius(16)
                .setBorderSize(1)
                .setBorderColor(Color.decode("#E2E8F0"))
                .setShadow(Shadow.of(new Color(15, 23, 42, 22), 0, 5, 12));
        card.addChild(label(title, 12, "#64748B", false)
                .setPosition(LocalAbsolutePosition.of(Point.of(18, 14))));
        card.addChild(new TextElement(value)
                .setFont(new Font(Font.DIALOG, Font.BOLD, 26))
                .setFontSize(26)
                .setColor(Color.decode("#0F172A"))
                .setWidth(180)
                .setHeight(36)
                .setLineHeight(34)
                .setTextAlign(TextAlign.LEFT)
                .setVerticalAlign(VerticalAlign.CENTER)
                .setPosition(LocalAbsolutePosition.of(Point.of(18, 36))));
        card.addChild(label(delta, 11, deltaColor, true)
                .setPosition(LocalAbsolutePosition.of(Point.of(18, 82))));
        return card;
    }

    /**
     * 统计区域内满足颜色条件的像素数量
     *
     * @param image     图片
     * @param x1        起始 X 坐标
     * @param y1        起始 Y 坐标
     * @param x2        结束 X 坐标
     * @param y2        结束 Y 坐标
     * @param predicate 像素颜色判断
     * @return 满足条件的像素数量
     */
    private int countPixels(BufferedImage image, int x1, int y1, int x2, int y2,
                            ColorPredicate predicate) {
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

    /**
     * 校验样张文件输出成功
     *
     * @param poster 海报对象
     * @param path   输出路径
     */
    private void assertOutput(EasyPoster poster, String path) {
        File output = new File(path);
        if (output.getParentFile() != null) {
            output.getParentFile().mkdirs();
        }
        poster.asFile("png", output.getPath());
        assertTrue(output.exists());
        assertTrue(output.length() > 0);
    }

    /**
     * 像素颜色判断接口
     */
    private interface ColorPredicate {
        boolean test(int r, int g, int b);
    }
}
