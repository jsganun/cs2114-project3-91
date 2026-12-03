package tests;

import classes.Park;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestPark {

    private Park park;

    @BeforeEach 
    public void setUp(){
        park = new Park();
    }

    @Test 
    public void testConstructor(){
        assertFalse(park.getActive());
        assertEquals(10, park.getAttractions().length);
        assertEquals(500, park.getVisitors().length);
        assertNull(park.getAttractions()[0]);
        assertNull(park.getVisitors()[0]);
    }

    @Test 
    public void testSetActive(){
        assertTrue(park.setActive(true));
        assertTrue(park.getActive());
        assertTrue(park.setActive(false));
        assertFalse(park.getActive());
    }

    @Test
    public void testSetActiveSameState(){
        assertFalse(park.setActive(false));
        assertFalse(park.getActive());
        park.setActive(true);
        assertFalse(park.setActive(true));
        assertTrue(park.getActive());
    }
    
    @Test 
    public void testAddAttraction(){
        assertTrue(park.addAttraction("Farris Wheel", 20, 10.0f));
        assertNotNull(park.getAttractions()[0]);
        assertFalse(park.addAttraction(null, 20, 10.0f));
        assertFalse(park.addAttraction("", 20, 10.0f));
        assertFalse(park.addAttraction("  ", 20, 10.0f));
        assertFalse(park.addAttraction("Farris Wheel", 0, 10.0f));
        assertFalse(park.addAttraction("Farris Wheel", -10, 10.0f));
        assertFalse(park.addAttraction("Farris Wheel", 1000000, 10.0f));
        assertFalse(park.addAttraction("Farris Wheel", 20, 0.0f));
        assertFalse(park.addAttraction("Farris Wheel", 20, -10.0f));
        assertFalse(park.addAttraction("Farris Wheel", 20, Float.NaN));
        assertFalse(park.addAttraction("Farris Wheel", 20, Float.POSITIVE_INFINITY));

        // Test the edges of the limits
        assertTrue(park.addAttraction("Small Ride", Park.MIN_CAPACITY, 1.0f));
        assertTrue(park.addAttraction("Big Ride", Park.MAX_CAPACITY, Park.MAX_DURATION));
        assertFalse(park.addAttraction("Too Big", Park.MAX_CAPACITY + 1, 10.0f));
        assertFalse(park.addAttraction("Too Long", 20, Park.MAX_DURATION + 1));
    }

    @Test
    public void testFindAttraction(){
        park.addAttraction("Farris Wheel", 20, 10.0f);
        assertEquals("Farris Wheel", park.findAttraction("Farris Wheel").getName());
        assertEquals("Farris Wheel", park.findAttraction("  FARRIS wheel ").getName());
        assertNull(park.findAttraction("Tea Cups"));
        assertNull(park.findAttraction(""));
        assertNull(park.findAttraction(null));
    }

    @Test
    public void testAddAttractionDuplicate(){
        assertTrue(park.addAttraction("Farris Wheel", 20, 10.0f));
        assertFalse(park.addAttraction("Farris Wheel", 10, 5.0f));
        assertFalse(park.addAttraction(" farris wheel ", 10, 5.0f));
        assertNull(park.getAttractions()[1]);
    }

    @Test
    public void testAddAttractionMax(){
        for (int i = 0; i < Park.MAX_ATTRACTIONS; i++){
            assertTrue(park.addAttraction("Farris Wheel" + i, 20, 10.0f));
        }
        assertFalse(park.addAttraction("One More Ride", 20, 10.0f));
    }

    @Test
    public void testRemoveAttraction(){
        park.addAttraction("Farris Wheel", 20, 10.0f);
        park.addAttraction("Tea Cups", 10, 5.0f);
        assertEquals("Farris Wheel", park.getAttractions()[0].getName());
        assertTrue(park.removeAttraction(park.getAttractions()[0].getId()));
        assertEquals("Tea Cups", park.getAttractions()[0].getName());
        assertNull(park.getAttractions()[1]);
    }

    @Test
    public void testRemoveAttractionInvalid(){
        assertFalse(park.removeAttraction(-1));
        assertFalse(park.removeAttraction(1000000));
    }

    @Test
    public void testAddVisitor(){
        park.setActive(true);
        assertTrue(park.addVisitor("Mike", 30.0f));
        assertNotNull(park.getVisitors()[0]);
        assertEquals("Mike", park.getVisitors()[0].getName());
        assertFalse(park.addVisitor(null, 30.0f));
        assertFalse(park.addVisitor("", 30.0f));
        assertFalse(park.addVisitor(" ", 30.0f));
        assertFalse(park.addVisitor("Mike", 0.0f));
        assertFalse(park.addVisitor("Mike", -10.0f));
        assertFalse(park.addVisitor("Mike", Float.NaN));
        assertFalse(park.addVisitor("Mike", Float.POSITIVE_INFINITY));
        assertFalse(park.addVisitor("Mike", Park.MAX_WAIT_TIME + 1));
    }

    @Test
    public void testAddVisitorClosed(){
        // The park starts closed
        assertFalse(park.addVisitor("Mike", 30.0f));
        assertFalse(park.addVisitor("Mike", 30.0f, true));
        assertNull(park.getVisitors()[0]);

        park.setActive(true);
        assertTrue(park.addVisitor("Mike", 30.0f));

        park.setActive(false);
        assertFalse(park.addVisitor("Gary", 30.0f));
        assertNull(park.getVisitors()[1]);
    }

    @Test
    public void testAddVisitorFastPass(){
        park.setActive(true);
        assertTrue(park.addVisitor("Mike", 30.0f, true));
        assertTrue(park.getVisitors()[0].getFastPass());
        assertTrue(park.addVisitor("Gary", 30.0f, false));
        assertFalse(park.getVisitors()[1].getFastPass());
        assertTrue(park.addVisitor("Sam", 30.0f));
        assertFalse(park.getVisitors()[2].getFastPass());
        assertFalse(park.addVisitor(null, 30.0f, true));
        assertFalse(park.addVisitor("Mike", -10.0f, true));
    }

    @Test
    public void testAddVisitorMax(){
        park.setActive(true);
        for (int i = 0; i < Park.MAX_VISITORS; i++){
            assertTrue(park.addVisitor("Gary "+ i, 10.0f));
        }
        assertFalse(park.addVisitor("Just One More", 10.0f));
    }

    @Test
    public void testRemoveVisitor() {
        park.setActive(true);
        park.addVisitor("Gimmly", 10.0f);
        park.addVisitor("Sam", 20.0f);
        assertEquals("Gimmly", park.getVisitors()[0].getName());
        assertTrue(park.removeVisitor(park.getVisitors()[0].getId()));
        assertEquals("Sam", park.getVisitors()[0].getName());
        assertNull(park.getVisitors()[1]);
    }

    @Test
    public void testRemoveVisitorInvalid(){
        assertFalse(park.removeVisitor(-1));
        assertFalse(park.removeVisitor(1000000));
    }
}