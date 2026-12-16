package com.bytefuture.easy.poster.ui.advance;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.element.advance.ContainerElement;
import com.bytefuture.easy.poster.element.advance.FlexContainer;
import com.bytefuture.easy.poster.element.advance.GridContainer;
import com.bytefuture.easy.poster.element.basic.CircleElement;
import com.bytefuture.easy.poster.element.basic.LineElement;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Direction;
import com.bytefuture.easy.poster.geometry.LocalAbsolutePosition;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.BaseLine;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.FlexDirection;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.GradientDirection;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.JustifyContent;
import com.bytefuture.easy.poster.model.Shadow;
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
 * 复杂 UI 效果样张输出测试，覆盖容器、Flex、Grid、裁剪、阴影、渐变、透明度、旋转与层级组合
 *
 * @author biaoy
 * @since 0.4.0
 */
public class ComplexUiEffectOutputTest {

    /**
     * 星云会员卡效果样张
     */
    @Test
    public void testMemberCardEffectOutput() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(720, 420)
                .background(Backgrounds.solid(Color.decode("#EEF2FA")))
                .build());

        ContainerElement<?> card = ContainerElement.of(640, 340)
                .setPadding(Margin.of(28))
                .setCornerRadius(28)
                .setClipContent(true)
                .setGradient(Gradient.of(new String[]{"#1E1B4B", "#3B2F93"},
                        GradientDirection.TOP_LEFT_RIGHT_BOTTOM))
                .setShadow(Shadow.of(new Color(30, 27, 75, 120), 0, 14, 24))
                .setPosition(AbsolutePosition.of(Point.of(40, 40)));

        card.addChild(new RectangleElement(170, 170)
                .setColor(new Color(255, 255, 255, 24))
                .setCornerRadius(CornerRadius.of(40))
                .setRotate(24)
                .setPosition(LocalAbsolutePosition.of(Point.of(380, 70))));
        card.addChild(new CircleElement(200, 200)
                .setColor(Color.decode("#8B5CF6"))
                .setAlpha(0.35F)
                .setPosition(LocalAbsolutePosition.of(Point.of(420, -80))));
        card.addChild(new CircleElement(140, 140)
                .setColor(Color.decode("#22D3EE"))
                .setAlpha(0.25F)
                .setPosition(LocalAbsolutePosition.of(Point.of(470, 190))));

        ContainerElement<?> avatar = ContainerElement.of(64, 64)
                .setCornerRadius(32)
                .setGradient(Gradient.of(new String[]{"#F472B6", "#8B5CF6"},
                        GradientDirection.TOP_LEFT_RIGHT_BOTTOM))
                .setShadow(Shadow.of(new Color(236, 72, 153, 90), 0, 6, 10));
        avatar.addChild(center(label("A", 26, "#FFFFFF", true), 64, 64));

        FlexContainer nameColumn = FlexContainer.of(240, 62)
                .setDirection(FlexDirection.COLUMN)
                .setGap(6)
                .setJustifyContent(JustifyContent.CENTER)
                .setAlignItems(ItemAlign.START);
        nameColumn.addChild(label("林小满", 26, "#FFFFFF", true));
        nameColumn.addChild(label("NEBULA · GOLD MEMBER", 11, "#A5B4FC", false).setLetterSpacing(2));

        FlexContainer identity = FlexContainer.of(330, 68)
                .setAlignItems(ItemAlign.CENTER)
                .setGap(14);
        identity.addChild(avatar);
        identity.addChild(nameColumn);

        ContainerElement<?> vipBadge = gradientPill(112, 36, 18, "#FDE68A", "#F59E0B",
                GradientDirection.LEFT_RIGHT, label("VIP 07", 14, "#422006", true));

        FlexContainer header = FlexContainer.of(584, 76)
                .setJustifyContent(JustifyContent.SPACE_BETWEEN)
                .setAlignItems(ItemAlign.CENTER)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 0)));
        header.addChild(identity);
        header.addChild(vipBadge);
        card.addChild(header);

        card.addChild(new RectangleElement(584, 1)
                .setColor(new Color(255, 255, 255, 46))
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 106))));

        GridContainer stats = GridContainer.of(584, 96)
                .setColumns(3)
                .setGap(24)
                .setHorizontalAlign(ItemAlign.START)
                .setVerticalAlign(ItemAlign.CENTER)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 124)));
        stats.addChild(statItem("128,640", "累计积分"));
        stats.addChild(statItem("¥ 2,480", "本月消费"));
        stats.addChild(statItem("Lv.07", "会员等级"));
        card.addChild(stats);

        FlexContainer footer = FlexContainer.of(584, 34)
                .setJustifyContent(JustifyContent.SPACE_BETWEEN)
                .setAlignItems(ItemAlign.CENTER)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 238)));
        footer.addChild(label("MEMBER NO.  8820 1947 3306", 12, "#C7D2FE", false).setLetterSpacing(1));
        ContainerElement<?> activePill = ContainerElement.of(78, 28)
                .setCornerRadius(14)
                .setColor(new Color(255, 255, 255, 25))
                .setBorderSize(1)
                .setBorderColor(new Color(165, 180, 252, 180));
        activePill.addChild(center(label("ACTIVE", 10, "#E0E7FF", true).setLetterSpacing(1), 78, 28));
        footer.addChild(activePill);
        card.addChild(footer);
        poster.addElement(card);

        BufferedImage image = poster.asImage();
        assertEquals(Color.decode("#EEF2FA").getRGB(), image.getRGB(10, 10));
        Color inside = new Color(image.getRGB(54, 240));
        assertTrue(inside.getBlue() > inside.getRed());
        assertTrue(inside.getRGB() != Color.decode("#EEF2FA").getRGB());

        assertOutput(poster, "output/layout/complex_member_card.png");
    }

    /**
     * 运营数据看板效果样张
     */
    @Test
    public void testDataDashboardEffectOutput() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(760, 560)
                .background(Backgrounds.solid(Color.decode("#F2F5FA")))
                .build());

        poster.addElement(label("运营数据看板", 26, "#0F172A", true)
                .setPosition(AbsolutePosition.of(Point.of(30, 24))));

        ContainerElement<?> livePill = ContainerElement.of(132, 32)
                .setCornerRadius(16)
                .setColor(Color.WHITE)
                .setBorderSize(1)
                .setBorderColor(Color.decode("#E2E8F0"))
                .setPosition(AbsolutePosition.of(Point.of(598, 28)));
        livePill.addChild(center(label("实时 · 12:30", 12, "#475569", true), 132, 32));
        poster.addElement(livePill);

        FlexContainer metrics = FlexContainer.of(700, 118)
                .setGap(20)
                .setAlignItems(ItemAlign.CENTER)
                .setPosition(AbsolutePosition.of(Point.of(30, 84)));
        metrics.addChild(metricCard("¥", "#4F46E5", "#818CF8", "今日收入", "¥ 28,640", "+12.5%"));
        metrics.addChild(metricCard("新", "#10B981", "#34D399", "新增用户", "3,286", "+8.2%"));
        metrics.addChild(metricCard("★", "#F59E0B", "#FBBF24", "履约率", "96.4%", "+2.1%"));
        poster.addElement(metrics);

        FlexContainer panels = FlexContainer.of(700, 292)
                .setGap(20)
                .setAlignItems(ItemAlign.START)
                .setPosition(AbsolutePosition.of(Point.of(30, 222)));

        ContainerElement<?> trendPanel = ContainerElement.of(430, 292)
                .setColor(Color.WHITE)
                .setCornerRadius(18)
                .setPadding(Margin.of(18))
                .setShadow(Shadow.of(new Color(15, 23, 42, 24), 0, 6, 16));
        trendPanel.addChild(label("近 7 日收入趋势", 16, "#0F172A", true)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 0))));
        trendPanel.addChild(label("单位：元", 11, "#94A3B8", false)
                .setPosition(LocalAbsolutePosition.of(Point.of(394, 4), Direction.TOP_RIGHT)));

        ContainerElement<?> chart = ContainerElement.of(394, 150)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 36)));
        int[] lineYs = {30, 72, 114};
        for (int y : lineYs) {
            chart.addChild(new RectangleElement(394, 1)
                    .setColor(Color.decode("#E2E8F0"))
                    .setPosition(LocalAbsolutePosition.of(Point.of(0, y))));
        }
        int[] barHeights = {88, 104, 76, 118, 102, 128, 112};
        for (int i = 0; i < barHeights.length; i++) {
            Gradient barGradient = i == 5
                    ? Gradient.of(new String[]{"#F59E0B", "#FCD34D"}, GradientDirection.TOP_BOTTOM)
                    : Gradient.of(new String[]{"#4F46E5", "#818CF8"}, GradientDirection.TOP_BOTTOM);
            chart.addChild(new RectangleElement(34, barHeights[i])
                    .setGradient(barGradient)
                    .setCornerRadius(CornerRadius.of(8, 8, 0, 0))
                    .setPosition(LocalAbsolutePosition.of(Point.of(i * 60, 150), Direction.LEFT_BOTTOM)));
        }
        trendPanel.addChild(chart);

        String[] days = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        ContainerElement<?> dayLabels = ContainerElement.of(394, 18)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 190)));
        for (int i = 0; i < days.length; i++) {
            dayLabels.addChild(label(days[i], 11, "#94A3B8", false)
                    .setPosition(LocalAbsolutePosition.of(Point.of(i * 60 + 17, 0), Direction.TOP_CENTER)));
        }
        trendPanel.addChild(dayLabels);
        trendPanel.addChild(label("日均 ¥ 20,457   ·   环比 +12.5%", 12, "#64748B", false)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 228))));
        panels.addChild(trendPanel);

        ContainerElement<?> sharePanel = ContainerElement.of(250, 292)
                .setColor(Color.WHITE)
                .setCornerRadius(18)
                .setPadding(Margin.of(18))
                .setShadow(Shadow.of(new Color(15, 23, 42, 24), 0, 6, 16));
        sharePanel.addChild(label("渠道占比", 16, "#0F172A", true)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 0))));
        sharePanel.addChild(new CircleElement(132, 132)
                .setGradient(Gradient.of(new String[]{"#6366F1", "#22D3EE"},
                        GradientDirection.TOP_LEFT_RIGHT_BOTTOM))
                .setShadow(Shadow.of(new Color(99, 102, 241, 70), 0, 8, 14))
                .setPosition(LocalAbsolutePosition.of(Point.of(41, 40))));
        sharePanel.addChild(new CircleElement(104, 104)
                .setColor(Color.WHITE)
                .setZIndex(1)
                .setPosition(LocalAbsolutePosition.of(Point.of(55, 54))));
        sharePanel.addChild(label("68%", 26, "#0F172A", true)
                .setZIndex(2)
                .setPosition(LocalAbsolutePosition.of(Point.of(107, 100), Direction.CENTER)));
        sharePanel.addChild(label("目标完成", 10, "#64748B", false)
                .setZIndex(2)
                .setPosition(LocalAbsolutePosition.of(Point.of(107, 126), Direction.CENTER)));

        FlexContainer legend = FlexContainer.of(214, 56)
                .setDirection(FlexDirection.COLUMN)
                .setGap(10)
                .setAlignItems(ItemAlign.START)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 192)));
        legend.addChild(legendRow("#4F46E5", "自然流量  64%"));
        legend.addChild(legendRow("#22D3EE", "活动引流  36%"));
        sharePanel.addChild(legend);
        panels.addChild(sharePanel);
        poster.addElement(panels);

        BufferedImage image = poster.asImage();
        assertEquals(Color.decode("#F2F5FA").getRGB(), image.getRGB(5, 5));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(38, 500));
        Color peak = new Color(image.getRGB(365, 310));
        assertTrue(peak.getRed() > 200 && peak.getBlue() < 150);
        assertEquals(Color.WHITE.getRGB(), image.getRGB(565, 346));
        Color ring = new Color(image.getRGB(605, 288));
        assertTrue(ring.getBlue() > ring.getRed());

        assertOutput(poster, "output/layout/complex_dashboard.png");
    }

    /**
     * 活动票券效果样张
     */
    @Test
    public void testEventTicketEffectOutput() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(720, 420)
                .background(Backgrounds.solid(Color.decode("#FFF7ED")))
                .build());

        FlexContainer ticket = FlexContainer.of(640, 300)
                .setCornerRadius(24)
                .setClipContent(true)
                .setColor(Color.WHITE)
                .setShadow(Shadow.of(new Color(124, 58, 237, 70), 0, 16, 24))
                .setPosition(AbsolutePosition.of(Point.of(40, 60)));

        FlexContainer left = FlexContainer.of(440, 300)
                .setDirection(FlexDirection.COLUMN)
                .setPadding(Margin.of(24))
                .setGap(12)
                .setAlignItems(ItemAlign.START)
                .setJustifyContent(JustifyContent.START);
        left.addChild(label("2026", 86, "#F3E8FF", true)
                .setRotate(-6)
                .setZIndex(-1)
                .setPosition(LocalAbsolutePosition.of(Point.of(196, 156))));

        FlexContainer topRow = FlexContainer.of(392, 28)
                .setJustifyContent(JustifyContent.SPACE_BETWEEN)
                .setAlignItems(ItemAlign.CENTER);
        ContainerElement<?> summerPill = gradientPill(140, 26, 13, "#7C3AED", "#DB2777",
                GradientDirection.LEFT_RIGHT, label("SUMMER 2026", 10, "#FFFFFF", true).setLetterSpacing(1));
        topRow.addChild(summerPill);
        topRow.addChild(label("NO. 004128", 12, "#94A3B8", false).setLetterSpacing(1));
        left.addChild(topRow);

        left.addChild(label("设计 · 无界", 34, "#111827", true));
        left.addChild(label("2026 产品设计趋势大会", 15, "#475569", false));

        GridContainer info = GridContainer.of(392, 76)
                .setColumns(2)
                .setGap(12)
                .setHorizontalAlign(ItemAlign.START)
                .setVerticalAlign(ItemAlign.CENTER);
        info.addChild(infoCell("DATE", "2026.08.18  14:00"));
        info.addChild(infoCell("VENUE", "上海 · 西岸艺术中心"));
        left.addChild(info);
        left.addChild(label("凭票入场 · 建议提前 30 分钟签到", 11, "#9CA3AF", false));
        ticket.addChild(left);

        ContainerElement<?> stub = ContainerElement.of(200, 300)
                .setColor(Color.decode("#F5F3FF"))
                .setPadding(Margin.of(20));
        stub.addChild(label("ADMIT ONE", 11, "#8B5CF6", true).setLetterSpacing(2)
                .setPosition(LocalAbsolutePosition.of(Point.of(80, 44), Direction.TOP_CENTER)));
        GridContainer qr = GridContainer.of(115, 115)
                .setColumns(9)
                .setGap(2)
                .setPosition(LocalAbsolutePosition.of(Point.of(80, 70), Direction.TOP_CENTER));
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                qr.addChild(new RectangleElement(11, 11)
                        .setColor(qrCellBlack(row, col) ? Color.decode("#111827") : Color.WHITE));
            }
        }
        stub.addChild(qr);
        stub.addChild(label("扫码签到", 12, "#6D28D9", false)
                .setPosition(LocalAbsolutePosition.of(Point.of(80, 196), Direction.TOP_CENTER)));
        ticket.addChild(stub);

        LineElement seam = new LineElement(Point.of(440, 16), Point.of(440, 284))
                .setBorderSize(2)
                .setDashPattern(new float[]{6F, 6F})
                .setColor(Color.decode("#CBD5E1"))
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 0)));
        ticket.addChild(seam);
        poster.addElement(ticket);

        poster.addCircleElement(14)
                .setColor(Color.decode("#FFF7ED"))
                .setPosition(AbsolutePosition.of(Point.of(466, 46)))
                .setZIndex(10);
        poster.addCircleElement(14)
                .setColor(Color.decode("#FFF7ED"))
                .setPosition(AbsolutePosition.of(Point.of(466, 346)))
                .setZIndex(10);

        BufferedImage image = poster.asImage();
        assertEquals(Color.decode("#FFF7ED").getRGB(), image.getRGB(5, 5));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(52, 200));
        assertEquals(Color.decode("#FFF7ED").getRGB(), image.getRGB(480, 70));
        assertEquals(Color.decode("#F5F3FF").getRGB(), image.getRGB(665, 100));
        assertEquals(Color.decode("#111827").getRGB(), image.getRGB(528, 155));
        assertEquals(Color.WHITE.getRGB(), image.getRGB(567, 155));

        assertOutput(poster, "output/layout/complex_event_ticket.png");
    }

    /**
     * 价格方案卡片效果样张
     */
    @Test
    public void testPricingPlansEffectOutput() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(780, 520)
                .background(Backgrounds.gradient(Gradient.of(
                        new String[]{"#EEF2FF", "#FDF2F8"}, GradientDirection.TOP_LEFT_RIGHT_BOTTOM)))
                .build());

        poster.addElement(new RectangleElement(240, 240)
                .setColor(Color.decode("#C7D2FE"))
                .setAlpha(0.35F)
                .setCornerRadius(CornerRadius.of(60))
                .setRotate(22)
                .setPosition(AbsolutePosition.of(Point.of(580, -60)))
                .setZIndex(-1));
        poster.addElement(new CircleElement(90)
                .setColor(Color.decode("#FBCFE8"))
                .setAlpha(0.45F)
                .setPosition(AbsolutePosition.of(Point.of(-50, 360)))
                .setZIndex(-1));
        poster.addElement(new RectangleElement(96, 96)
                .setColor(Color.decode("#DDD6FE"))
                .setAlpha(0.5F)
                .setCornerRadius(CornerRadius.of(26))
                .setRotate(-18)
                .setPosition(AbsolutePosition.of(Point.of(690, 420)))
                .setZIndex(-1));

        poster.addElement(label("选择适合你的方案", 26, "#1E1B4B", true)
                .setPosition(AbsolutePosition.of(Point.of(40, 28))));
        poster.addElement(label("按月付 · 随时升级 · 随时取消", 13, "#6B7280", false)
                .setPosition(AbsolutePosition.of(Point.of(40, 74))));

        FlexContainer plans = FlexContainer.of(700, 350)
                .setGap(20)
                .setAlignItems(ItemAlign.CENTER)
                .setPosition(AbsolutePosition.of(Point.of(40, 118)));
        plans.addChild(planCard("基础版", "59", "适合个人创作者",
                new String[]{"10 个海报项目", "基础模板库", "PNG 导出", "社区支持"}, "立即选择", false));
        plans.addChild(planCard("专业版", "129", "适合成长型团队",
                new String[]{"无限海报项目", "全部模板与容器", "PDF 多格式输出", "优先技术支持"}, "立即升级", true));
        plans.addChild(planCard("旗舰版", "299", "适合企业级应用",
                new String[]{"团队协作空间", "私有模板管理", "专属客户成功", "SLA 服务保障"}, "联系销售", false));
        poster.addElement(plans);

        BufferedImage image = poster.asImage();
        assertEquals(Color.WHITE.getRGB(), image.getRGB(48, 300));
        assertTrue(image.getRGB(42, 127) != Color.WHITE.getRGB());
        Color featuredBg = new Color(image.getRGB(290, 200));
        assertTrue(featuredBg.getBlue() > featuredBg.getRed());
        assertTrue(featuredBg.getBlue() < 200);
        Color badgePixel = new Color(image.getRGB(434, 145));
        assertTrue(badgePixel.getRed() > badgePixel.getBlue() + 50);

        assertOutput(poster, "output/layout/complex_pricing_plans.png");
    }

    /**
     * 层叠横幅效果样张
     */
    @Test
    public void testLayeredBannerEffectOutput() {
        EasyPoster poster = new EasyPoster(PosterOptions.builder()
                .size(760, 480)
                .background(Backgrounds.solid(Color.decode("#0B1020")))
                .build());

        ContainerElement<?> banner = ContainerElement.of(700, 320)
                .setPadding(Margin.of(36))
                .setCornerRadius(28)
                .setClipContent(true)
                .setGradient(Gradient.of(new String[]{"#0F172A", "#1E3A8A"},
                        GradientDirection.TOP_LEFT_RIGHT_BOTTOM))
                .setShadow(Shadow.of(new Color(37, 99, 235, 80), 0, 16, 28))
                .setPosition(AbsolutePosition.of(Point.of(30, 40)));

        banner.addChild(new RectangleElement(260, 260)
                .setGradient(Gradient.of(new String[]{"#EC4899", "#8B5CF6"},
                        GradientDirection.TOP_LEFT_RIGHT_BOTTOM))
                .setAlpha(0.35F)
                .setCornerRadius(CornerRadius.of(64))
                .setRotate(28)
                .setZIndex(-1)
                .setPosition(LocalAbsolutePosition.of(Point.of(400, -40))));
        banner.addChild(new CircleElement(200, 200)
                .setColor(Color.decode("#22D3EE"))
                .setAlpha(0.32F)
                .setZIndex(-1)
                .setPosition(LocalAbsolutePosition.of(Point.of(500, 40))));
        banner.addChild(new CircleElement(110, 110)
                .setColor(new Color(0, 0, 0, 0))
                .setBorderSize(16)
                .setBorderColor(new Color(147, 197, 253, 190))
                .setZIndex(-1)
                .setPosition(LocalAbsolutePosition.of(Point.of(460, 140))));

        FlexContainer content = FlexContainer.of(628, 248)
                .setDirection(FlexDirection.COLUMN)
                .setGap(14)
                .setJustifyContent(JustifyContent.CENTER)
                .setAlignItems(ItemAlign.START)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 0)));
        content.addChild(gradientPill(168, 28, 14, "#22D3EE", "#6366F1",
                GradientDirection.LEFT_RIGHT, label("NEW RELEASE · 0.4.0", 10, "#FFFFFF", true).setLetterSpacing(1)));
        content.addChild(new TextElement("让每一张海报\n都拥有布局能力")
                .setFontSize(34)
                .setFontStyle(Font.BOLD)
                .setColor(Color.WHITE)
                .setLineHeight(48));
        content.addChild(label("Container / Flex / Grid · 一套全新的布局引擎", 13, "#BFDBFE", false)
                .setLetterSpacing(1));

        FlexContainer actions = FlexContainer.of(300, 36)
                .setAlignItems(ItemAlign.CENTER)
                .setGap(12);
        actions.addChild(gradientPill(120, 36, 18, "#22D3EE", "#3B82F6",
                GradientDirection.LEFT_RIGHT, label("立即体验", 12, "#FFFFFF", true)));
        ContainerElement<?> ghostButton = ContainerElement.of(116, 36)
                .setCornerRadius(18)
                .setColor(new Color(255, 255, 255, 22))
                .setBorderSize(1)
                .setBorderColor(new Color(147, 197, 253, 150));
        ghostButton.addChild(center(label("查看文档", 12, "#DBEAFE", true), 116, 36));
        actions.addChild(ghostButton);
        content.addChild(actions);
        banner.addChild(content);
        poster.addElement(banner);

        ContainerElement<?> versionBadge = ContainerElement.of(132, 62)
                .setCornerRadius(18)
                .setGradient(Gradient.of(new String[]{"#F97316", "#EF4444"},
                        GradientDirection.TOP_LEFT_RIGHT_BOTTOM))
                .setRotate(-8)
                .setPosition(AbsolutePosition.of(Point.of(598, 312)));
        versionBadge.addChild(center(label("v0.4.0", 20, "#FFFFFF", true), 132, 62));
        poster.addElement(versionBadge);

        poster.addElement(label("EASY POSTER · LAYOUT SYSTEM 0.4.0", 12, "#64748B", false)
                .setLetterSpacing(3)
                .setPosition(AbsolutePosition.of(Point.of(30, 420))));

        FlexContainer dots = FlexContainer.of(46, 10)
                .setGap(8)
                .setPosition(AbsolutePosition.of(Point.of(684, 422)));
        dots.addChild(new CircleElement(5).setColor(Color.decode("#22D3EE")));
        dots.addChild(new CircleElement(5).setColor(Color.decode("#818CF8")));
        dots.addChild(new CircleElement(5).setColor(Color.decode("#F472B6")));
        poster.addElement(dots);

        BufferedImage image = poster.asImage();
        assertEquals(Color.decode("#0B1020").getRGB(), image.getRGB(5, 5));
        Color bannerPixel = new Color(image.getRGB(100, 100));
        assertTrue(bannerPixel.getBlue() > bannerPixel.getRed());
        assertTrue(bannerPixel.getRGB() != Color.decode("#0B1020").getRGB());
        int warmPixels = 0;
        for (int x = 590; x < 740; x++) {
            for (int y = 300; y < 390; y++) {
                Color current = new Color(image.getRGB(x, y));
                if (current.getRed() > 160 && current.getRed() > current.getBlue() + 60) {
                    warmPixels++;
                }
            }
        }
        assertTrue(warmPixels > 500);

        assertOutput(poster, "output/layout/complex_layered_banner.png");
    }

    /**
     * 创建带字体颜色与粗细的文本元素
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
     * 将子元素锚定到容器中心点
     *
     * @param child    子元素
     * @param width    容器宽度
     * @param height   容器高度
     * @return 带居中定位的子元素
     */
    private AbstractElement<?> center(AbstractElement<?> child, int width, int height) {
        child.setPosition(LocalAbsolutePosition.of(Point.of(width / 2, height / 2), Direction.CENTER));
        return child;
    }

    /**
     * 创建渐变胶囊容器并居中放置子元素
     *
     * @param width     宽度
     * @param height    高度
     * @param radius    圆角半径
     * @param fromColor 渐变起始颜色
     * @param toColor   渐变结束颜色
     * @param direction 渐变方向
     * @param child     子元素
     * @return 胶囊容器
     */
    private ContainerElement<?> gradientPill(int width, int height, int radius, String fromColor,
                                             String toColor, GradientDirection direction, AbstractElement<?> child) {
        ContainerElement<?> pill = ContainerElement.of(width, height)
                .setCornerRadius(radius)
                .setGradient(Gradient.of(new String[]{fromColor, toColor}, direction));
        pill.addChild(center(child, width, height));
        return pill;
    }

    /**
     * 创建会员卡统计项
     *
     * @param value 数值文本
     * @param name  指标名称
     * @return 统计项容器
     */
    private FlexContainer statItem(String value, String name) {
        FlexContainer item = FlexContainer.of(170, 68)
                .setDirection(FlexDirection.COLUMN)
                .setGap(8)
                .setJustifyContent(JustifyContent.CENTER)
                .setAlignItems(ItemAlign.START);
        item.addChild(label(value, 24, "#FFFFFF", true));
        item.addChild(label(name, 12, "#A5B4FC", false));
        return item;
    }

    /**
     * 创建数据看板指标卡
     *
     * @param icon   图标文本
     * @param from   图标渐变起始颜色
     * @param to     图标渐变结束颜色
     * @param title  指标名称
     * @param value  指标数值
     * @param growth 增长文本
     * @return 指标卡容器
     */
    private ContainerElement<?> metricCard(String icon, String from, String to,
                                           String title, String value, String growth) {
        ContainerElement<?> card = ContainerElement.of(220, 118)
                .setColor(Color.WHITE)
                .setCornerRadius(16)
                .setPadding(Margin.of(16))
                .setBorderSize(1)
                .setBorderColor(Color.decode("#E2E8F0"))
                .setShadow(Shadow.of(new Color(15, 23, 42, 26), 0, 6, 14));
        ContainerElement<?> iconTile = gradientPill(34, 34, 10, from, to, GradientDirection.TOP_BOTTOM,
                label(icon, 15, "#FFFFFF", true));
        iconTile.setPosition(LocalAbsolutePosition.of(Point.of(0, 0)));
        card.addChild(iconTile);
        card.addChild(label(title, 13, "#64748B", false)
                .setPosition(LocalAbsolutePosition.of(Point.of(46, 8))));
        card.addChild(label(growth, 11, "#16A34A", true)
                .setPosition(LocalAbsolutePosition.of(Point.of(188, 8), Direction.TOP_RIGHT)));
        card.addChild(label(value, 22, "#0F172A", true)
                .setPosition(LocalAbsolutePosition.of(Point.of(0, 48))));
        return card;
    }

    /**
     * 创建渠道图例行
     *
     * @param dotColor 色点颜色
     * @param text     图例文本
     * @return 图例行容器
     */
    private FlexContainer legendRow(String dotColor, String text) {
        FlexContainer row = FlexContainer.of(214, 18)
                .setAlignItems(ItemAlign.CENTER)
                .setGap(8);
        row.addChild(new CircleElement(8, 8).setColor(Color.decode(dotColor)));
        row.addChild(label(text, 12, "#475569", false));
        return row;
    }

    /**
     * 创建票券信息单元格
     *
     * @param title 字段标题
     * @param value 字段值
     * @return 信息单元格容器
     */
    private FlexContainer infoCell(String title, String value) {
        FlexContainer cell = FlexContainer.of(176, 48)
                .setDirection(FlexDirection.COLUMN)
                .setGap(4)
                .setJustifyContent(JustifyContent.CENTER)
                .setAlignItems(ItemAlign.START);
        cell.addChild(label(title, 10, "#94A3B8", true).setLetterSpacing(1));
        cell.addChild(label(value, 14, "#1F2937", true));
        return cell;
    }

    /**
     * 计算二维码占位图案单元格颜色
     *
     * @param row 行下标
     * @param col 列下标
     * @return 深色单元格返回 true
     */
    private boolean qrCellBlack(int row, int col) {
        int[][] origins = {{0, 0}, {6, 0}, {0, 6}};
        for (int[] origin : origins) {
            int dr = row - origin[0];
            int dc = col - origin[1];
            if (dr >= 0 && dr < 3 && dc >= 0 && dc < 3) {
                return true;
            }
        }
        return ((row * 3 + col * 5 + row * col) % 4) == 0;
    }

    /**
     * 创建价格方案卡片
     *
     * @param name       方案名称
     * @param price      价格数值
     * @param desc       方案说明
     * @param features   权益列表
     * @param buttonText 按钮文本
     * @param featured   是否为推荐方案
     * @return 方案卡片容器
     */
    private FlexContainer planCard(String name, String price, String desc, String[] features,
                                   String buttonText, boolean featured) {
        int cardHeight = featured ? 350 : 320;
        Color titleColor = featured ? Color.WHITE : Color.decode("#0F172A");
        Color descColor = featured ? Color.decode("#DDD6FE") : Color.decode("#6B7280");
        Color featureColor = featured ? Color.decode("#E0E7FF") : Color.decode("#374151");

        FlexContainer card = FlexContainer.of(220, cardHeight)
                .setDirection(FlexDirection.COLUMN)
                .setPadding(Margin.of(20))
                .setGap(4)
                .setAlignItems(ItemAlign.START)
                .setJustifyContent(JustifyContent.SPACE_BETWEEN)
                .setCornerRadius(22)
                .setClipContent(true);
        if (featured) {
            card.setGradient(Gradient.of(new String[]{"#312E81", "#4C1D95"},
                    GradientDirection.TOP_LEFT_RIGHT_BOTTOM));
            card.setShadow(Shadow.of(new Color(76, 29, 149, 110), 0, 16, 28));
        } else {
            card.setColor(Color.WHITE);
            card.setShadow(Shadow.of(new Color(30, 27, 75, 34), 0, 10, 20));
        }

        card.addChild(new CircleElement(120, 120)
                .setColor(featured ? Color.WHITE : Color.decode("#EEF2FF"))
                .setAlpha(featured ? 0.12F : 1F)
                .setZIndex(-1)
                .setPosition(LocalAbsolutePosition.of(Point.of(108, -48))));

        card.addChild(new TextElement(name).setFontSize(16).setFontStyle(Font.BOLD).setColor(titleColor));

        FlexContainer priceRow = FlexContainer.of(180, 44)
                .setAlignItems(ItemAlign.END)
                .setGap(4);
        priceRow.addChild(new TextElement("¥" + price).setFontSize(32).setFontStyle(Font.BOLD).setColor(titleColor));
        priceRow.addChild(new TextElement("/月").setFontSize(12)
                .setColor(featured ? Color.decode("#C7D2FE") : Color.decode("#6B7280")));
        card.addChild(priceRow);

        card.addChild(new TextElement(desc).setFontSize(12).setColor(descColor));
        card.addChild(new RectangleElement(180, 1)
                .setColor(featured ? new Color(255, 255, 255, 70) : Color.decode("#E5E7EB")));

        FlexContainer featureList = FlexContainer.of(180, 100)
                .setDirection(FlexDirection.COLUMN)
                .setGap(8)
                .setAlignItems(ItemAlign.START);
        for (String feature : features) {
            featureList.addChild(new TextElement("• " + feature).setFontSize(12).setColor(featureColor));
        }
        card.addChild(featureList);

        ContainerElement<?> button = ContainerElement.of(180, 36)
                .setCornerRadius(18);
        if (featured) {
            button.setGradient(Gradient.of(new String[]{"#FBBF24", "#F59E0B"}, GradientDirection.LEFT_RIGHT));
        } else {
            button.setColor(Color.decode("#EEF2FF"));
        }
        button.addChild(center(label(buttonText, 12, featured ? "#422006" : "#4338CA", true), 180, 36));
        card.addChild(button);

        if (featured) {
            ContainerElement<?> badge = gradientPill(50, 22, 11, "#FDE68A", "#F59E0B",
                    GradientDirection.LEFT_RIGHT, label("推荐", 10, "#78350F", true));
            badge.setPosition(LocalAbsolutePosition.of(Point.of(180, 0), Direction.TOP_RIGHT));
            card.addChild(badge);
        }
        return card;
    }

    /**
     * 校验样张文件输出成功
     *
     * @param poster 海报对象
     * @param path   输出路径
     */
    private void assertOutput(EasyPoster poster, String path) {
        new File("output/layout").mkdirs();
        File output = new File(path);
        poster.asFile("png", output.getPath());
        assertTrue(output.exists());
        assertTrue(output.length() > 0);
    }
}
