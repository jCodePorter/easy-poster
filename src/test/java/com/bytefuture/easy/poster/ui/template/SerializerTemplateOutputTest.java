package com.bytefuture.easy.poster.ui.template;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderer;
import com.bytefuture.easy.poster.template.serialize.PosterSerializer;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.assertEquals;

/**
 * 模板导出与往返 UI 输出测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class SerializerTemplateOutputTest {

    /**
     * 将模板渲染结果导出为 JSON 后再次渲染，输出往返对比样张
     */
    @Test
    public void testRoundTripTemplateOutput() {
        String json = "{"
                + "\"version\":1,\"width\":600,\"height\":450,"
                + "\"background\":{\"type\":\"gradient\",\"colors\":[\"#EAF2FF\",\"#FFFFFF\"],"
                + "\"direction\":\"TOP_BOTTOM\"},"
                + "\"elements\":["
                + "{\"type\":\"text\",\"text\":\"模板往返导出\",\"fontSize\":32,\"color\":\"#1F2D3D\","
                + "\"textAlign\":\"CENTER\",\"letterSpacing\":2,"
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"TOP_CENTER\",\"margin\":{\"top\":24}}},"
                + "{\"type\":\"image\",\"src\":\"classpath:logo.png\",\"width\":100,\"height\":100,"
                + "\"clip\":{\"shape\":\"CIRCLE\"},\"border\":{\"size\":4,\"color\":\"#FFFFFF\"},"
                + "\"position\":{\"mode\":\"absolute\",\"x\":40,\"y\":280}},"
                + "{\"type\":\"rectangle\",\"width\":200,\"height\":80,\"arcWidth\":16,\"arcHeight\":16,"
                + "\"color\":\"#4E7DF0\",\"alpha\":0.85,"
                + "\"position\":{\"mode\":\"absolute\",\"x\":170,\"y\":290}},"
                + "{\"type\":\"circle\",\"width\":60,\"height\":60,\"color\":\"#4ECDC4\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":400,\"y\":300}},"
                + "{\"type\":\"line\",\"start\":{\"x\":40,\"y\":410},\"end\":{\"x\":560,\"y\":410},"
                + "\"borderSize\":3,\"lineStyle\":\"DASH\",\"arrow\":{\"direction\":\"BOTH\",\"size\":12}},"
                + "{\"type\":\"qrcode\",\"content\":\"https://github.com/jCodePorter/easy-poster\","
                + "\"width\":56,\"height\":56,\"position\":{\"mode\":\"absolute\",\"x\":500,\"y\":300}},"
                + "{\"type\":\"fivePointedStar\",\"radius\":24,\"color\":\"#FF6B6B\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":100,\"y\":170}},"
                + "{\"type\":\"regularPolygon\",\"radius\":28,\"edges\":6,\"color\":\"#FFC542\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":260,\"y\":170}}"
                + "]}";

        PosterTemplate template = new TemplateParser().parse(json);
        EasyPoster poster = TemplateRenderer.toPoster(template, null);

        String exported = PosterSerializer.toJson(poster);
        PosterTemplate roundTrip = new TemplateParser().parse(exported);
        EasyPoster restored = TemplateRenderer.toPoster(roundTrip, null);

        assertEquals(poster.getOptions().getWidth(), restored.getOptions().getWidth());
        assertEquals(poster.getOptions().getHeight(), restored.getOptions().getHeight());
        new File("output/templates").mkdirs();
        restored.asFile("png", "output/templates/template_roundtrip.png");
        restored.asFile("pdf", "output/templates/template_roundtrip.pdf");
    }
}
