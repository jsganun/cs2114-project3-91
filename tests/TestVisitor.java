package tests;

import classes.Visitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestVisitor {
    
    private Visitor visitor1;
    private Visitor visitor2;
    private Visitor visitor3;

    @BeforeEach 
    public void setUp(){
        visitor1 = new Visitor ("Daniel", 30.0f);
        visitor2 = new Visitor ("Starla", 45.0f);
        visitor3 = new Visitor("Daniel", 45.0f);
    }

    @Test
    public void testConstructor(){
        assertEquals("Daniel", visitor1.getName());
        assertEquals("Starla", visitor2.getName());
        assertEquals(30.0f, visitor1.getMaxWaitTime());
        assertEquals(45.0f, visitor2.getMaxWaitTime());
    }

    @Test
    public void testConstructorInvalid(){
        assertThrows(IllegalArgumentException.class, () -> new Visitor(null, 30.0f));
        assertThrows(IllegalArgumentException.class, () -> new Visitor(" ", 30.0f));
        assertThrows(IllegalArgumentException.class, () -> new Visitor("Mike", 0.0f));
        assertThrows(IllegalArgumentException.class, () -> new Visitor("Mike", -5.0f, true));
        assertThrows(IllegalArgumentException.class, () -> new Visitor("Mike", Float.NaN, true));
    }

    @Test
    public void testFastPass(){
        assertFalse(visitor1.getFastPass());
        assertTrue(new Visitor("Mike", 30.0f, true).getFastPass());
        assertFalse(new Visitor("Mike", 30.0f, false).getFastPass());
    }

    @SuppressWarnings("unlikely-arg-type")
    @Test
    public void testEquals(){
        assertTrue(visitor1.equals(visitor1));
        assertFalse(visitor1.equals(null));
        assertFalse(visitor1.equals("Daniel"));
        assertFalse(visitor1.equals(visitor2));
        assertFalse(visitor1.equals(visitor3));
        assertFalse(visitor2.equals(visitor3));
    }

    @Test
    public void testTimeWaited(){
        assertEquals(0.0f, visitor1.getTimeWaited());
        visitor1.addTimeWaited(1.5f);
        visitor1.addTimeWaited(2.0f);
        assertEquals(3.5f, visitor1.getTimeWaited());
        visitor1.addTimeWaited(0.0f);
        assertEquals(3.5f, visitor1.getTimeWaited());

        visitor1.resetTimeWaited();
        assertEquals(0.0f, visitor1.getTimeWaited());

        // Test bad input
        assertThrows(IllegalArgumentException.class, () -> visitor1.addTimeWaited(-1.0f));
        assertThrows(IllegalArgumentException.class, () -> visitor1.addTimeWaited(Float.NaN));
        assertThrows(IllegalArgumentException.class,
            () -> visitor1.addTimeWaited(Float.POSITIVE_INFINITY));
        assertEquals(0.0f, visitor1.getTimeWaited());
    }

    @Test
    public void testStatus(){
        assertEquals(Visitor.Status.NOT_IN_LINE, visitor1.getStatus());
        assertNull(visitor1.getAttractionName());

        // Joining a line starts the wait over
        visitor1.addTimeWaited(2.0f);
        visitor1.joinLine("Coaster");
        assertEquals(Visitor.Status.WAITING, visitor1.getStatus());
        assertEquals("Coaster", visitor1.getAttractionName());
        assertEquals(0.0f, visitor1.getTimeWaited());

        visitor1.board();
        assertEquals(Visitor.Status.RODE, visitor1.getStatus());

        visitor1.joinLine("Tea Cups");
        assertEquals("Tea Cups", visitor1.getAttractionName());
        visitor1.giveUp();
        assertEquals(Visitor.Status.GAVE_UP, visitor1.getStatus());

        visitor1.joinLine("Tea Cups");
        visitor1.leaveLine();
        assertEquals(Visitor.Status.NOT_IN_LINE, visitor1.getStatus());

        // Test bad input
        assertThrows(IllegalArgumentException.class, () -> visitor2.joinLine(null));
        assertThrows(IllegalArgumentException.class, () -> visitor2.joinLine(" "));
        assertEquals(Visitor.Status.NOT_IN_LINE, visitor2.getStatus());
    }

    @Test
    public void testID(){
        assertNotEquals(visitor1.getId(), visitor2.getId());
        assertNotEquals(visitor2.getId(), visitor3.getId());
        assertNotEquals(visitor1.getId(), visitor3.getId());
    }
}