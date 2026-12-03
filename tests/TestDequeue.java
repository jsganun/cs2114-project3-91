package tests;

import classes.Dequeue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the Dequeue class
 * 
 * @author Jonathan Ganun (jsganun)
 * @version 11/5/2026
 */
public class TestDequeue {

    private Dequeue<String> blank;
    private Dequeue<String> dequeue;

    @BeforeEach
    public void setUp() {

        blank = new Dequeue<>();
        dequeue = new Dequeue<>();

        dequeue.add("A");
        dequeue.add("B");
        dequeue.add("C");
        dequeue.add("D");
        dequeue.add("E");
    }

    @Test
    public void testAdd() {
        blank.add("first");
        blank.add("second");

        assertEquals(2, blank.size());
        assertEquals("first", blank.peek());
        assertEquals("{first, second}", blank.toString());
        assertThrows(IllegalArgumentException.class, () -> blank.add(null));
    }

    @Test
    public void testRemove() {
        assertEquals("A", dequeue.remove());
        assertEquals("B", dequeue.remove());
        assertEquals("C", dequeue.remove());
        assertEquals("D", dequeue.remove());
        assertEquals("E", dequeue.remove());
        assertTrue(dequeue.isEmpty());
        assertThrows(NoSuchElementException.class, dequeue::remove);
    }

    @Test
    public void testPeek() {
        assertEquals("A", dequeue.peek());
        assertEquals(5, dequeue.size());
        assertThrows(NoSuchElementException.class, blank::peek);
    }

    @Test
    public void testSize() {
        assertEquals(0, blank.size());
        assertEquals(5, dequeue.size());

        dequeue.remove();
        assertEquals(4, dequeue.size());
    }

    @Test
    public void testIsEmpty() {
        assertTrue(blank.isEmpty());
        assertFalse(dequeue.isEmpty());

        dequeue.clear();
        assertTrue(dequeue.isEmpty());
    }

    @Test
    public void testClear() {
        dequeue.clear();

        assertEquals(0, dequeue.size());
        assertTrue(dequeue.isEmpty());
        assertThrows(NoSuchElementException.class, dequeue::peek);

        dequeue.add("after clear");
        assertEquals("after clear", dequeue.peek());
        assertEquals(1, dequeue.size());
    }

    @Test
    public void testFind() {
        assertEquals(0, dequeue.find("A"));
        assertEquals(2, dequeue.find("C"));
        assertEquals(4, dequeue.find("E"));
        assertEquals(-1, dequeue.find("missing"));
        assertEquals(-1, blank.find("missing"));
        assertThrows(IllegalArgumentException.class, () -> dequeue.find(null));
    }

    @Test
    public void testInterleavedAddAndRemove() {
        blank.add("A");
        blank.add("B");
        assertEquals("A", blank.remove());
        blank.add("C");
        assertEquals("B", blank.remove());
        blank.add("D");
        assertEquals("C", blank.remove());
        assertEquals("D", blank.remove());
        assertTrue(blank.isEmpty());

        // Adding after the queue empties still works
        blank.add("E");
        assertEquals("E", blank.peek());
        assertEquals(1, blank.size());
    }

    @Test
    public void testIterator() {

        // Test walking the queue from front to back
        String order = "";
        for (String item : dequeue) {
            order += item;
        }
        assertEquals("ABCDE", order);
        assertFalse(blank.iterator().hasNext());

        // Test removing the front, a middle element, and the back
        Iterator<String> iterator = dequeue.iterator();
        assertThrows(IllegalStateException.class, () -> iterator.remove());
        assertEquals("A", iterator.next());
        iterator.remove();
        assertThrows(IllegalStateException.class, () -> iterator.remove());
        assertEquals("B", iterator.next());
        assertEquals("C", iterator.next());
        iterator.remove();
        assertEquals("D", iterator.next());
        assertEquals("E", iterator.next());
        iterator.remove();
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, () -> iterator.next());
        assertEquals("{B, D}", dequeue.toString());
        assertEquals(2, dequeue.size());

        // Test adding to the back after the last element was removed
        dequeue.add("F");
        assertEquals("{B, D, F}", dequeue.toString());

        // Test removing every element empties the queue
        Iterator<String> all = dequeue.iterator();
        while (all.hasNext()) {
            all.next();
            all.remove();
        }
        assertTrue(dequeue.isEmpty());
        dequeue.add("G");
        assertEquals("{G}", dequeue.toString());
        assertEquals("G", dequeue.peek());
    }

    @Test
    public void testToString() {
        assertEquals("{}", blank.toString());
        assertEquals("{A, B, C, D, E}", dequeue.toString());
    }
}
