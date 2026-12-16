package com.bytefuture.easy.poster.ui.template;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderer;
import org.junit.Test;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * 模板渲染 UI 输出测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class TemplateOutputTest {

    /**
     * 渲染包含全部基础元素的模板，输出 PNG 与 PDF
     */
    @Test
    public void testBasicTemplateOutput() {
        String json = "{"
                + "\"version\":1,\"width\":750,\"height\":1000,"
                + "\"background\":{\"type\":\"gradient\",\"colors\":[\"#EAF2FF\",\"#FFFFFF\"],"
                + "\"direction\":\"TOP_BOTTOM\"},"
                + "\"elements\":["
                + "{\"type\":\"image\",\"src\":\"classpath:logo.png\",\"width\":120,\"height\":120,"
                + "\"clip\":{\"shape\":\"CIRCLE\"},\"border\":{\"size\":4,\"color\":\"#FFFFFF\"},"
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"TOP_LEFT\","
                + "\"margin\":{\"left\":40,\"top\":40}}},"
                + "{\"type\":\"text\",\"text\":\"欢迎 ${name}\",\"fontSize\":44,"
                + "\"color\":\"#1F2D3D\",\"textAlign\":\"CENTER\","
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"TOP_CENTER\","
                + "\"margin\":{\"top\":70}}},"
                + "{\"type\":\"text\",\"spans\":["
                + "{\"text\":\"Easy \",\"fontSize\":20,\"color\":\"#4E7DF0\"},"
                + "{\"text\":\"Poster\",\"fontSize\":20,\"color\":\"#FF6B6B\",\"underline\":true}],"
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"TOP_CENTER\","
                + "\"margin\":{\"top\":140}}},"
                + "{\"type\":\"rectangle\",\"width\":300,\"height\":160,"
                + "\"gradient\":{\"colors\":[\"#74A5FF\",\"#CEFF7E\"],\"direction\":\"LEFT_RIGHT\"},"
                + "\"cornerRadius\":20,"
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"BOTTOM_CENTER\","
                + "\"margin\":{\"bottom\":150}}},"
                + "{\"type\":\"circle\",\"radius\":30,\"color\":\"#FFB020\","
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"LEFT_CENTER\","
                + "\"margin\":{\"left\":60}}},"
                + "{\"type\":\"line\",\"start\":{\"x\":60,\"y\":620},\"end\":{\"x\":690,\"y\":620},"
                + "\"borderSize\":3,\"color\":\"#4E7DF0\",\"lineStyle\":\"DASH\","
                + "\"arrow\":{\"direction\":\"END\",\"size\":12}},"
                + "{\"type\":\"qrcode\",\"content\":\"https://github.com/jCodePorter/easy-poster\","
                + "\"width\":100,\"height\":100,"
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"TOP_RIGHT\","
                + "\"margin\":{\"right\":40,\"top\":40}}},"
                + "{\"type\":\"fivePointedStar\",\"radius\":30,\"color\":\"#FF6B6B\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":80,\"y\":760}},"
                + "{\"type\":\"regularPolygon\",\"radius\":40,\"edges\":6,\"color\":\"#4ECDC4\","
                + "\"position\":{\"mode\":\"absolute\",\"x\":80,\"y\":860}}"
                + "]}";

        PosterTemplate template = new TemplateParser().parse(json);
        Map<String, Object> data = new HashMap<>();
        data.put("name", "设计海报");

        EasyPoster poster = TemplateRenderer.toPoster(template, data);
        new File("output/templates").mkdirs();
        poster.asFile("png", "output/templates/template_basic.png");
        poster.asFile("pdf", "output/templates/template_basic.pdf");
    }
}
