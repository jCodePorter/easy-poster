package com.bytefuture.easy.poster.element;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.advance.RepeatElement;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import org.junit.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 元素管理功能测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class ElementManagerTest {

    @Test
    public void testAddAndGetElement() {
        EasyPoster poster = new EasyPoster(100, 100);
        RectangleElement a = rect("a", 0);
        RectangleElement b = new RectangleElement(10, 10);

        poster.addElement(a);
        poster.addElement(b);

        assertSame(a, poster.getElement("a"));
        assertNull(poster.getElement("missing"));
        assertNull(poster.getElement(null));
        assertEquals(2, poster.getElements().size());
    }

    @Test
    public void testDuplicateIdRejected() {
        EasyPoster poster = new EasyPoster(100, 100);
        poster.addElement(rect("dup", 0));
        try {
            poster.addElement(rect("dup", 1));
            fail("expected PosterException");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("dup"));
        }
        try {
            poster.addElement(null);
            fail("expected PosterException");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("null"));
        }
    }

    @Test
    public void testFindElementsKeepsOrderAndSnapshot() {
        EasyPoster poster = new EasyPoster(100, 100);
        RectangleElement a = rect("card-a", 0);
        RectangleElement b = rect("item-b", 0);
        RectangleElement c = rect("card-c", 0);
        poster.addElement(a);
        poster.addElement(b);
        poster.addElement(c);

        List<IElement> found = poster.findElements(e -> e.getId() != null && e.getId().startsWith("card"));

        assertEquals(2, found.size());
        assertSame(a, found.get(0));
        assertSame(c, found.get(1));
        try {
            found.add(b);
            fail("expected unsupported operation");
        } catch (UnsupportedOperationException e) {
            // snapshot is immutable
        }
        try {
            poster.findElements(null);
            fail("expected PosterException");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("predicate"));
        }
    }

    @Test
    public void testRemoveKeepsOtherElements() {
        EasyPoster poster = new EasyPoster(100, 100);
        RectangleElement a = rect("a", 0);
        RectangleElement b = rect("b", 0);
        RectangleElement c = rect("c", 0);
        poster.addElement(a);
        poster.addElement(b);
        poster.addElement(c);

        assertSame(b, poster.removeElement("b"));
        assertNull(poster.removeElement("b"));
        assertTrue(poster.removeElement(a));
        assertFalse(poster.removeElement(a));
        assertFalse(poster.removeElement((IElement) null));

        assertEquals(1, poster.getElements().size());
        assertSame(c, poster.getElements().get(0));
        assertEquals("c", poster.getElement("c").getId());
    }

    @Test
    public void testUpdateElement() {
        EasyPoster poster = new EasyPoster(100, 100);
        RectangleElement a = rect("a", 0);
        poster.addElement(a);
        poster.addElement(rect("b", 0));

        assertTrue(poster.updateElement("a", e -> ((AbstractElement<?>) e).setZIndex(9)));
        assertEquals(9, a.getZIndex());
        assertFalse(poster.updateElement("missing", e -> {
        }));

        try {
            poster.updateElement("a", e -> ((AbstractElement<?>) e).setId("b"));
            fail("expected duplicate id exception");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("b"));
        }
        try {
            poster.updateElement("a", null);
            fail("expected PosterException");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("updater"));
        }
    }

    @Test
    public void testReplaceElementPreservesSlotAndInheritsId() {
        EasyPoster poster = new EasyPoster(100, 100);
        RectangleElement a = rect("a", 2);
        RectangleElement b = rect("b", 5);
        poster.addElement(a);
        poster.addElement(b);
        TextElement replacement = new TextElement("replaced");
        replacement.setZIndex(7);

        IElement previous = poster.replaceElement("a", replacement);

        assertSame(a, previous);
        assertSame(replacement, poster.getElements().get(0));
        assertSame(b, poster.getElements().get(1));
        assertEquals("a", replacement.getId());
        assertEquals(7, replacement.getZIndex());
        assertSame(replacement, poster.getElement("a"));

        assertNull(poster.replaceElement("missing", new TextElement("x")));
        try {
            poster.replaceElement("a", null);
            fail("expected PosterException");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("replacement"));
        }
        try {
            poster.replaceElement("a", new TextElement("conflict").setId("b"));
            fail("expected duplicate id exception");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("b"));
        }
    }

    @Test
    public void testClearElements() {
        EasyPoster poster = new EasyPoster(100, 100);
        poster.addElement(rect("a", 0));
        poster.addElement(rect("b", 1));

        poster.clearElements();

        assertTrue(poster.getElements().isEmpty());
        assertNull(poster.getElement("a"));
    }

    @Test
    public void testRepeatElementMetadata() {
        RepeatElement repeat = new RepeatElement(new RectangleElement(10, 10));
        repeat.setId("pattern").setZIndex(3);
        EasyPoster poster = new EasyPoster(100, 100);
        poster.addElement(repeat);

        assertSame(repeat, poster.getElement("pattern"));
        assertEquals(3, repeat.getZIndex());

        IElement previous = poster.replaceElement("pattern", new RepeatElement(new RectangleElement(5, 5)));
        assertSame(repeat, previous);
        assertEquals("pattern", poster.getElement("pattern").getId());
    }

    @Test
    public void testZIndexOverridesAddOrderAndKeepsStableOrder() {
        EasyPoster poster = new EasyPoster(40, 40);
        RectangleElement high = rect("high", 5);
        high.setColor(Color.RED);
        RectangleElement low = rect("low", 1);
        low.setColor(Color.BLUE);
        poster.addElement(high);
        poster.addElement(low);

        BufferedImage image = poster.asImage();
        assertEquals(Color.RED.getRGB(), image.getRGB(10, 10));
        assertEquals("high", poster.getElements().get(0).getId());
        assertEquals("low", poster.getElements().get(1).getId());
    }

    @Test
    public void testSameZIndexKeepsInsertionOrder() {
        EasyPoster poster = new EasyPoster(40, 40);
        RectangleElement first = rect("first", 2);
        first.setColor(Color.RED);
        RectangleElement second = rect("second", 2);
        second.setColor(Color.BLUE);
        poster.addElement(first);
        poster.addElement(second);

        BufferedImage image = poster.asImage();
        assertEquals(Color.BLUE.getRGB(), image.getRGB(10, 10));

        first.setZIndex(3);
        BufferedImage updated = poster.asImage();
        assertEquals(Color.RED.getRGB(), updated.getRGB(10, 10));
    }

    private RectangleElement rect(String id, int zIndex) {
        RectangleElement rect = new RectangleElement(40, 40);
        rect.setPosition(AbsolutePosition.of(Point.of(0, 0)));
        rect.setId(id);
        rect.setZIndex(zIndex);
        return rect;
    }
}
