package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.template.serialize.PosterSerializer;
import org.junit.Test;

import java.awt.image.BufferedImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

/**
 * 元素元数据模板编解码功能测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class ElementMetadataTemplateTest {

    private final TemplateParser parser = new TemplateParser();

    @Test
    public void testIdAndZIndexDecoded() {
        String json = "{\"width\":120,\"height\":120,\"elements\":["
                + "{\"type\":\"rectangle\",\"id\":\"top\",\"zIndex\":3,\"width\":60,\"height\":60,"
                + "\"color\":\"#FF0000\",\"position\":{\"mode\":\"absolute\",\"x\":0,\"y\":0}},"
                + "{\"type\":\"rectangle\",\"id\":\"bottom\",\"width\":60,\"height\":60,"
                + "\"color\":\"#0000FF\",\"position\":{\"mode\":\"absolute\",\"x\":0,\"y\":0}},"
                + "{\"type\":\"repeat\",\"id\":\"pattern\",\"zIndex\":4,"
                + "\"element\":{\"type\":\"rectangle\",\"width\":10,\"height\":10},"
                + "\"layout\":{\"rows\":2,\"cols\":2}}]}";

        PosterTemplate template = parser.parse(json);
        assertEquals(Integer.valueOf(3), template.getElements().get(0).getZIndex());

        EasyPoster poster = TemplateRenderer.toPoster(template, null);
        IElement top = poster.getElement("top");
        IElement bottom = poster.getElement("bottom");
        assertNotNull(top);
        assertNotNull(bottom);
        assertEquals(3, top.getZIndex());
        assertEquals(0, bottom.getZIndex());
        assertEquals(4, poster.getElement("pattern").getZIndex());

        BufferedImage image = poster.asImage();
        assertEquals(0xFFFF0000, image.getRGB(10, 10));
    }

    @Test
    public void testIdAndZIndexSerializedRoundTrip() {
        String json = "{\"width\":100,\"height\":100,\"elements\":["
                + "{\"type\":\"rectangle\",\"id\":\"card\",\"zIndex\":2,\"width\":40,\"height\":40}]}";
        EasyPoster poster = TemplateRenderer.toPoster(parser.parse(json), null);

        String exported = PosterSerializer.toJson(poster);
        PosterTemplate roundTrip = parser.parse(exported);
        assertEquals("card", roundTrip.getElements().get(0).getId());
        assertEquals(Integer.valueOf(2), roundTrip.getElements().get(0).getZIndex());

        EasyPoster restored = TemplateRenderer.toPoster(roundTrip, null);
        assertNotNull(restored.getElement("card"));
        assertEquals(2, restored.getElement("card").getZIndex());
        assertSame(restored.getElements().get(0), restored.getElement("card"));
    }
}
