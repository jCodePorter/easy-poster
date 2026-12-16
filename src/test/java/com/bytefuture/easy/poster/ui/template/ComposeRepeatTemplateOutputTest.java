package com.bytefuture.easy.poster.ui.template;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.template.PosterTemplate;
import com.bytefuture.easy.poster.template.TemplateParser;
import com.bytefuture.easy.poster.template.TemplateRenderer;
import org.junit.Test;

/**
 * 组合与平铺模板 UI 输出测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class ComposeRepeatTemplateOutputTest {

    /**
     * 渲染组合元素模板并输出 PNG
     */
    @Test
    public void testComposeTemplateOutput() {
        String json = "{"
                + "\"version\":1,\"width\":600,\"height\":400,"
                + "\"background\":{\"type\":\"solid\",\"color\":\"#FFFFFF\"},"
                + "\"elements\":["
                + "{\"type\":\"compose\","
                + "\"base\":{\"type\":\"image\",\"src\":\"classpath:logo.png\",\"width\":120,\"height\":120,"
                + "\"clip\":{\"shape\":\"CIRCLE\"},"
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"CENTER\"}},"
                + "\"children\":["
                + "{\"direction\":\"BOTTOM\",\"element\":{\"type\":\"text\",\"text\":\"ByteFuture\","
                + "\"fontSize\":24,\"color\":\"#1F2D3D\","
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"TOP_CENTER\","
                + "\"margin\":{\"top\":16}}}},"
                + "{\"direction\":\"BOTTOM\",\"follow\":true,\"element\":{\"type\":\"text\","
                + "\"text\":\"一个技术分享的公众号\",\"fontSize\":16,\"color\":\"#7A869A\","
                + "\"position\":{\"mode\":\"relative\",\"anchor\":\"TOP_CENTER\","
                + "\"margin\":{\"top\":8}}}}]}"
                + "]}";

        PosterTemplate template = new TemplateParser().parse(json);
        EasyPoster poster = TemplateRenderer.toPoster(template, null);
        new java.io.File("output/templates").mkdirs();
        poster.asFile("png", "output/templates/template_compose.png");
    }

    /**
     * 渲染平铺元素模板并输出 PNG
     */
    @Test
    public void testRepeatTemplateOutput() {
        String json = "{"
                + "\"version\":1,\"width\":600,\"height\":400,"
                + "\"background\":{\"type\":\"gradient\",\"colors\":[\"#FFFFFF\",\"#EAF2FF\"],"
                + "\"direction\":\"TOP_BOTTOM\"},"
                + "\"elements\":["
                + "{\"type\":\"repeat\","
                + "\"element\":{\"type\":\"text\",\"text\":\"${mark}\",\"fontSize\":26,\"color\":\"#B9C6DB\"},"
                + "\"xInterval\":40,\"yInterval\":30,"
                + "\"layout\":{\"rows\":3,\"cols\":4,\"margin\":{\"left\":30,\"top\":30}}}"
                + "]}";

        PosterTemplate template = new TemplateParser().parse(json);
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("mark", "Easy Poster");
        EasyPoster poster = TemplateRenderer.toPoster(template, data);
        new java.io.File("output/templates").mkdirs();
        poster.asFile("png", "output/templates/template_repeat.png");
    }
}
