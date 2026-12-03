package tests;

import classes.Attraction;
import classes.Park;
import classes.Visitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
    public void testConstructorInvalid(){
        assertThrows(IllegalArgumentException.class, () -> new Park(-1.0f));
        assertThrows(IllegalArgumentException.class, () -> new Park(Float.NaN));
        assertThrows(IllegalArgumentException.class, () -> new Park(Float.POSITIVE_INFINITY));
        assertEquals(0.0f, park.getArrivalInterval());
        assertEquals(2.0f, new Park(2.0f).getArrivalInterval());
    }

    @Test
    public void testTickArrivals(){
        Park busy = new Park(2.0f);
        busy.setActive(true);
        busy.addAttraction("Coaster", 10, 5.0f);
        Attraction coaster = busy.findAttraction("Coaster");
        coaster.setActive(true);

        // The first visitor arrives after 2 minutes and joins the only ride
        assertEquals(0, busy.tick(1.0f));
        assertEquals(1, busy.tick(1.0f));
        Visitor guest = busy.getVisitors()[0];
        assertEquals("Guest 1", guest.getName());
        assertEquals(Visitor.Status.WAITING, guest.getStatus());
        assertEquals("Coaster", guest.getAttractionName());

        // One long tick brings in one visitor every 2 minutes, and every
        // fourth one has a fast pass
        assertEquals(3, busy.tick(6.0f));
        assertFalse(busy.getVisitors()[2].getFastPass());
        assertTrue(busy.getVisitors()[3].getFastPass());
        assertEquals(3, coaster.getLineSize(false));
        assertEquals(1, coaster.getLineSize(true));

        // No one arrives while the park is closed
        busy.setActive(false);
        assertEquals(0, busy.tick(10.0f));
        assertNull(busy.getVisitors()[4]);

        // No one arrives when no ride is open
        busy.setActive(true);
        coaster.setActive(false);
        assertEquals(0, busy.tick(10.0f));
        assertNull(busy.getVisitors()[4]);

        // A park made without an interval never brings anyone in
        park.setActive(true);
        park.addAttraction("Tea Cups", 4, 3.0f);
        park.findAttraction("Tea Cups").setActive(true);
        assertEquals(0, park.tick(30.0f));
        assertNull(park.getVisitors()[0]);
    }

    @Test
    public void testTickChoosesShortestWait(){
        Park busy = new Park(1.0f);
        busy.setActive(true);
        busy.addAttraction("Coaster", 2, 10.0f);
        busy.addAttraction("Tea Cups", 2, 10.0f);
        Attraction coaster = busy.findAttraction("Coaster");
        Attraction teaCups = busy.findAttraction("Tea Cups");
        coaster.setActive(true);
        teaCups.setActive(true);

        // The coaster starts a round, so the tea cups have the shorter wait
        coaster.addVisitor(new Visitor("Rider", 100.0f));
        assertEquals(1, busy.tick(1.0f));
        assertEquals(0, coaster.getLineSize(false));
        assertEquals(1, teaCups.getLineSize(false));
    }

    @Test
    public void testTickRunsAttractions(){
        park.setActive(true);
        park.addAttraction("Coaster", 2, 5.0f);
        Attraction coaster = park.findAttraction("Coaster");
        coaster.setActive(true);
        coaster.addVisitor(new Visitor("Rider", 100.0f));

        assertEquals(0, park.tick(2.0f));
        assertEquals(1, coaster.getTotalRiders());
        assertEquals(3.0f, coaster.getCurrDuration());

        // Test bad input
        assertThrows(IllegalArgumentException.class, () -> park.tick(-1.0f));
        assertThrows(IllegalArgumentException.class, () -> park.tick(Float.NaN));
        assertEquals(0, park.tick(0.0f));
    }

    @Test
    public void testGetBusiestAttraction(){
        assertNull(park.getBusiestAttraction());

        park.addAttraction("Coaster", 2, 5.0f);
        park.addAttraction("Tea Cups", 2, 5.0f);
        Attraction coaster = park.findAttraction("Coaster");
        Attraction teaCups = park.findAttraction("Tea Cups");
        coaster.setActive(true);
        teaCups.setActive(true);
        assertNull(park.getBusiestAttraction());

        teaCups.addVisitor(new Visitor("A", 100.0f));
        coaster.addVisitor(new Visitor("B", 100.0f));
        coaster.addVisitor(new Visitor("C", 100.0f));
        park.tick(1.0f);
        assertEquals(coaster, park.getBusiestAttraction());
    }

    @Test
    public void testRemoveAttractionSendsLineAway(){
        park.setActive(true);
        park.addAttraction("Coaster", 4, 5.0f);
        Attraction coaster = park.findAttraction("Coaster");
        coaster.setActive(true);
        Visitor waiting = new Visitor("Waiting", 100.0f);
        coaster.addVisitor(waiting);

        assertTrue(park.removeAttraction(coaster.getId()));
        assertEquals(Visitor.Status.NOT_IN_LINE, waiting.getStatus());
        assertFalse(coaster.getActive());
    }

    @Test
    public void testRemoveVisitorInvalid(){
        assertFalse(park.removeVisitor(-1));
        assertFalse(park.removeVisitor(1000000));
    }
}