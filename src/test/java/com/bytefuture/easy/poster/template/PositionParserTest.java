package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.Position;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

/**
 * 定位解析功能测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class PositionParserTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    public void testStringDirection() throws Exception {
        Position position = parse("\"CENTER\"");
        Point point = position.calculate(1000, 1000, 10, 10);

        assertEquals(495, point.getX());
        assertEquals(495, point.getY());
    }

    @Test
    public void testDirectionIgnoresCaseAndUnderscore() throws Exception {
        Position position = parse("\"bottom_center\"");
        Point point = position.calculate(1000, 1000, 10, 10);

        assertEquals(495, point.getX());
        assertEquals(990, point.getY());
    }

    @Test
    public void testAbsolutePositionDefaultsTopLeft() throws Exception {
        Position position = parse("{\"mode\":\"absolute\",\"x\":40,\"y\":300}");
        Point point = position.calculate(1000, 1000, 10, 10);

        assertEquals(40, point.getX());
        assertEquals(300, point.getY());
    }

    @Test
    public void testAbsolutePositionWithAnchor() throws Exception {
        Position position = parse("{\"mode\":\"ABSOLUTE\",\"x\":40,\"y\":300,\"anchor\":\"RIGHT_BOTTOM\"}");
        Point point = position.calculate(1000, 1000, 10, 10);

        assertEquals(30, point.getX());
        assertEquals(290, point.getY());
    }

    @Test
    public void testRelativePositionWithObjectMargin() throws Exception {
        Position position = parse("{\"mode\":\"relative\",\"anchor\":\"BOTTOM_CENTER\","
                + "\"margin\":{\"bottom\":60}}");
        Point point = position.calculate(1000, 1000, 10, 10);

        assertEquals(495, point.getX());
        assertEquals(930, point.getY());
    }

    @Test
    public void testRelativePositionWithNumberMargin() throws Exception {
        Position position = parse("{\"mode\":\"relative\",\"anchor\":\"TOP_LEFT\",\"margin\":25}");
        Point point = position.calculate(1000, 1000, 10, 10);

        assertEquals(25, point.getX());
        assertEquals(25, point.getY());
    }

    @Test
    public void testRelativePositionWithArrayMargin() throws Exception {
        Position position = parse("{\"mode\":\"relative\",\"anchor\":\"TOP_LEFT\","
                + "\"margin\":[1,2,3,4]}");
        Point point = position.calculate(1000, 1000, 10, 10);

        assertEquals(1, point.getX());
        assertEquals(2, point.getY());
    }

    @Test
    public void testRelativePositionWithoutMargin() throws Exception {
        Position position = parse("{\"mode\":\"relative\",\"anchor\":\"TOP_LEFT\"}");
        Point point = position.calculate(1000, 1000, 10, 10);

        assertEquals(0, point.getX());
        assertEquals(0, point.getY());
    }

    @Test
    public void testNullPosition() {
        assertNull(PositionParser.parse(null, "position"));
    }

    @Test
    public void testMissingMode() throws Exception {
        assertTemplateException("{\"anchor\":\"CENTER\"}", "position", "mode");
    }

    @Test
    public void testMissingAbsoluteX() throws Exception {
        assertTemplateException("{\"mode\":\"absolute\",\"y\":300}", "position.x", "x");
    }

    @Test
    public void testRelativeRequiresAnchor() throws Exception {
        assertTemplateException("{\"mode\":\"relative\"}", "position", "anchor");
    }

    @Test
    public void testUnsupportedMode() throws Exception {
        assertTemplateException("{\"mode\":\"fixed\",\"x\":1,\"y\":1}", "position", "fixed");
    }

    @Test
    public void testInvalidMarginArray() throws Exception {
        assertTemplateException("{\"mode\":\"relative\",\"anchor\":\"CENTER\",\"margin\":[1,2]}",
                "position.margin", "4");
    }

    @Test
    public void testInvalidDirection() throws Exception {
        try {
            PositionParser.parseDirection("MIDDLE", "position");
            fail("expected TemplateException");
        } catch (TemplateException e) {
            assertEquals("position", e.getPath());
        }
    }

    private Position parse(String json) throws Exception {
        JsonNode node = objectMapper.readTree(json);
        return PositionParser.parse(node, "position");
    }

    private void assertTemplateException(String json, String expectedPath, String messagePart) throws Exception {
        try {
            parse(json);
            fail("expected TemplateException");
        } catch (TemplateException e) {
            assertEquals(expectedPath, e.getPath());
            if (!e.getMessage().contains(messagePart)) {
                fail("unexpected message: " + e.getMessage());
            }
        }
    }
}
