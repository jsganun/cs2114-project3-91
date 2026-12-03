package tests;

import classes.Attraction;
import classes.Dequeue;
import classes.Statistic;
import classes.Visitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

public class TestAttraction {

    private Attraction attraction;
    private Attraction singleAttraction;
    private Attraction emptyAttraction;
    private Visitor normalVisitor;
    private Visitor fastVisitor;
    private Visitor firstNormalVisitor;
    private Visitor firstFastVisitor;

    @BeforeEach
    public void setUp() {
        attraction = new Attraction("Test Attraction", 10, 5.0f);
        attraction.setActive(true);
        singleAttraction = new Attraction("Single Attraction", 1, 5.0f);
        singleAttraction.setActive(true);
        emptyAttraction = new Attraction("Test Empty Attraction", 10, 5.0f);
        emptyAttraction.setActive(true);

        for (int i = 1; i <= 5; i++) {
            Visitor normTemp = new Visitor(String.format("%d", i), 5.0f, false);
            Visitor fastTemp = new Visitor(String.format("%d", i), 5.0f, true);

            if (i == 1) {
                firstNormalVisitor = normTemp;
                firstFastVisitor = fastTemp;
            }
            
            assertTrue(attraction.addVisitor(normTemp));
            assertTrue(attraction.addVisitor(fastTemp));
        }

        normalVisitor = new Visitor("Test Visitor", 10.0f, false);
        fastVisitor = new Visitor("Test Fast Visitor", 10.00f, true);
    }

    @Test
    public void testConstructorInvalid() {
        assertThrows(IllegalArgumentException.class, () -> new Attraction(null, 10, 5.0f));
        assertThrows(IllegalArgumentException.class, () -> new Attraction(" ", 10, 5.0f));
        assertThrows(IllegalArgumentException.class, () -> new Attraction("Ride", 0, 5.0f));
        assertThrows(IllegalArgumentException.class, () -> new Attraction("Ride", 10, 0f));
        assertThrows(IllegalArgumentException.class, () -> new Attraction("Ride", 10, Float.NaN));
    }

    @Test
    public void testGetId() {
        Attraction attraction1 = new Attraction("Another", 10, 5.0f);
        Attraction attraction2 = new Attraction("Another", 10, 5.0f);
        assertEquals(1, attraction2.getId() - attraction1.getId());
    }

    @Test
    public void testGetName() {
        assertEquals("Test Attraction", attraction.getName());
    }

    @Test
    public void testGetActive() {
        assertTrue(attraction.getActive());
        attraction.setActive(false);
        assertFalse(attraction.getActive());
    }

    @Test
    public void testGetCapacity() {
        assertEquals(10, attraction.getCapacity());
    }

    @Test
    public void testGetDuration() {
        assertEquals(5.0f, attraction.getDuration());
    }

    @Test
    public void testGetCurrDuration() {
        assertEquals(0.0f, attraction.getCurrDuration());
    }

    @Test
    public void testGetVisitors() {

        // Test Regular Visitors
        Dequeue<Visitor> normal = attraction.getVisitors(false);
        assertNotNull(normal);
        assertEquals(5, normal.size());
        assertSame(firstNormalVisitor, normal.peek());

        // Test Fast Visitors
        Dequeue<Visitor> fast = attraction.getVisitors(true);
        assertNotNull(fast);
        assertEquals(5, fast.size());
        assertSame(firstFastVisitor, fast.peek());
    }

    @Test
    public void testGetLineSize() {

        // Test Regular Visitors
        assertEquals(5, attraction.getLineSize(false));
        attraction.removeVisitor(false);
        assertEquals(4, attraction.getLineSize(false));

        // Test Fast Visitors
        assertEquals(5, attraction.getLineSize(true));
        attraction.removeVisitor(true);
        assertEquals(4, attraction.getLineSize(true));
        
        // Test Empty Lines
        assertEquals(0, emptyAttraction.getLineSize(false));
        assertEquals(0, emptyAttraction.getLineSize(true));
    }

    @Test
    public void testSetActive() {
        assertTrue(attraction.getActive());

        // Test opening an attraction that is already open keeps its lines
        attraction.setActive(true);
        assertTrue(attraction.getActive());
        assertEquals(5, attraction.getLineSize(false));
        assertEquals(5, attraction.getLineSize(true));

        attraction.setActive(false);
        assertFalse(attraction.getActive());
        assertTrue(attraction.getVisitors(false).isEmpty());
        assertTrue(attraction.getVisitors(true).isEmpty());
        assertEquals(0.0f, attraction.getCurrDuration());
    }

    @Test
    public void testAddVisitor() {

        // Test Regular Visitor
        assertTrue(attraction.addVisitor(normalVisitor));

        // Test Fast Visitor
        assertTrue(attraction.addVisitor(fastVisitor));

        // Test Failures (Inactive & Null)
        attraction.setActive(false);
        assertFalse(attraction.addVisitor(new Visitor("Inactive visitor", 20.0f)));
        
        attraction.setActive(true);
        assertThrows(IllegalArgumentException.class, () -> attraction.addVisitor(null));
    }

    @Test
    public void testRemoveVisitor() {

        // Test Regular Visitor
        assertSame(firstNormalVisitor, attraction.removeVisitor(false));
        assertEquals(4, attraction.getVisitors(false).size());

        // Test Fast Visitor
        assertSame(firstFastVisitor, attraction.removeVisitor(true));
        assertEquals(4, attraction.getVisitors(true).size());

        // Test Empty Removals
        attraction.getVisitors(false).clear();
        attraction.getVisitors(true).clear();
        assertThrows(NoSuchElementException.class, () -> attraction.removeVisitor(false));
        assertThrows(NoSuchElementException.class, () -> attraction.removeVisitor(true));
    }

    @Test
    public void testRemainingRounds() {

        // Test First Normal Visitor & Hypothetical when Idle
        assertEquals(0, attraction.remainingRounds(firstNormalVisitor));
        assertEquals(1, attraction.remainingRounds(false));

        // Test First Fast Visitor & Hypothetical when Idle
        assertEquals(0, attraction.remainingRounds(firstFastVisitor));
        assertEquals(0, attraction.remainingRounds(true));

        // Setup for next tests
        attraction.tick(2.0f);
        attraction.addVisitor(firstNormalVisitor);
        attraction.addVisitor(firstFastVisitor);
        for (int i = 1; i < 5; i++) {
            Visitor reg = new Visitor(String.format("%d", i), 50.0f, false);
            Visitor fast = new Visitor(String.format("%d", i), 50.0f, false);
            attraction.addVisitor(reg);
            attraction.addVisitor(fast);
        }

        // Test First Normal Visitor & Hypothetical when not Idle
        assertEquals(1, attraction.remainingRounds(firstNormalVisitor));
        assertEquals(2, attraction.remainingRounds(false));

        // Test First Fast Visitor & Hypothetical when not Idle
        assertEquals(1, attraction.remainingRounds(firstFastVisitor));
        assertEquals(1, attraction.remainingRounds(true));

        // Setup for next tests
        attraction.getVisitors(false).clear();
        attraction.getVisitors(true).clear();
        attraction.tick(3.0f);

        // Test Fast Visitor Ratio Overflow & Normal Ratio
        Visitor[] regulars = new Visitor[5];
        Visitor[] fasts = new Visitor[25];
        for (int i = 0; i < 5; i++) {
            Visitor reg = new Visitor(String.format("%d", i), 50.0f, false);
            attraction.addVisitor(reg);
            regulars[i] = reg;
        }
        for (int i = 0; i < 25; i++) {
            Visitor fast = new Visitor(String.format("%d", i), 50.0f, true);
            attraction.addVisitor(fast);
            fasts[i] = fast;
        }
        
        assertEquals(0, attraction.remainingRounds(regulars[1]));
        assertEquals(0, attraction.remainingRounds(fasts[7]));
        assertEquals(1, attraction.remainingRounds(regulars[3]));
        assertEquals(1, attraction.remainingRounds(fasts[15]));
        assertEquals(2, attraction.remainingRounds(regulars[4]));
        assertEquals(2, attraction.remainingRounds(fasts[24]));
        
        // Setup for next tests
        attraction.getVisitors(false).clear();
        attraction.getVisitors(true).clear();

        // Test Normal Visitor Ratio Overflow & Normal Ratio
        regulars = new Visitor[9];
        fasts = new Visitor[21];
        for (int i = 0; i < 9; i++) {
            Visitor reg = new Visitor(String.format("%d", i), 50.0f, false);
            attraction.addVisitor(reg);
            regulars[i] = reg;
        }
        for (int i = 0; i < 21; i++) {
            Visitor fast = new Visitor(String.format("%d", i), 50.0f, true);
            attraction.addVisitor(fast);
            fasts[i] = fast;
        }

        assertEquals(0, attraction.remainingRounds(regulars[1]));
        assertEquals(0, attraction.remainingRounds(fasts[7]));
        assertEquals(1, attraction.remainingRounds(regulars[3]));
        assertEquals(1, attraction.remainingRounds(fasts[15]));
        assertEquals(2, attraction.remainingRounds(regulars[8]));
        assertEquals(2, attraction.remainingRounds(fasts[20]));

        // Test Null Visitor
        assertThrows(IllegalArgumentException.class, () -> attraction.remainingRounds(null));

        // Test Not in Line Visitor
        assertThrows(NoSuchElementException.class, () -> attraction.remainingRounds(normalVisitor));
    }

    @Test
    public void testRemainingTime() {

        // Test First Normal Visitor & Hypothetical when Idle
        assertEquals(0f, attraction.remainingTime(firstNormalVisitor));
        assertEquals(attraction.getDuration(), attraction.remainingTime(false));

        // Test First Fast Visitor & Hypothetical when Idle
        assertEquals(0f, attraction.remainingTime(firstFastVisitor));
        assertEquals(0f, attraction.remainingTime(true));

        // Setup for next tests
        attraction.tick(2.0f);
        attraction.addVisitor(firstNormalVisitor);
        attraction.addVisitor(firstFastVisitor);
        for (int i = 1; i < 5; i++) {
            Visitor reg = new Visitor(String.format("%d", i), 50.0f, false);
            Visitor fast = new Visitor(String.format("%d", i), 50.0f, false);
            attraction.addVisitor(reg);
            attraction.addVisitor(fast);
        }

        // Test First Normal Visitor & Hypothetical when not Idle
        assertEquals(attraction.getCurrDuration(), attraction.remainingTime(firstNormalVisitor));
        assertEquals(attraction.getCurrDuration() + attraction.getDuration(), attraction.remainingTime(false));

        // Test First Fast Visitor & Hypothetical when not Idle
        assertEquals(attraction.getCurrDuration(), attraction.remainingTime(firstFastVisitor));
        assertEquals(attraction.getCurrDuration(), attraction.remainingTime(true));

        // Setup for next tests
        attraction.getVisitors(false).clear();
        attraction.getVisitors(true).clear();
        attraction.tick(3.0f);

        // Test Fast Visitor Ratio Overflow & Normal Ratio
        Visitor[] regulars = new Visitor[5];
        Visitor[] fasts = new Visitor[255];
        for (int i = 0; i < 5; i++) {
            Visitor reg = new Visitor(String.format("%d", i), 50.0f, false);
            attraction.addVisitor(reg);
            regulars[i] = reg;
        }
        for (int i = 0; i < 25; i++) {
            Visitor fast = new Visitor(String.format("%d", i), 50.0f, true);
            attraction.addVisitor(fast);
            fasts[i] = fast;
        }
        
        assertEquals(0f, attraction.remainingTime(regulars[1]));
        assertEquals(0f, attraction.remainingTime(fasts[7]));
        assertEquals(attraction.getDuration(), attraction.remainingTime(regulars[3]));
        assertEquals(attraction.getDuration(), attraction.remainingTime(fasts[15]));
        assertEquals(attraction.getDuration() * 2f, attraction.remainingTime(regulars[4]));
        assertEquals(attraction.getDuration() * 2f, attraction.remainingTime(fasts[24]));
        
        // Setup for next tests
        attraction.getVisitors(false).clear();
        attraction.getVisitors(true).clear();

        // Test Normal Visitor Ratio Overflow & Normal Ratio
        regulars = new Visitor[9];
        fasts = new Visitor[21];
        for (int i = 0; i < 9; i++) {
            Visitor reg = new Visitor(String.format("%d", i), 50.0f, false);
            attraction.addVisitor(reg);
            regulars[i] = reg;

        }
        for (int i = 0; i < 21; i++) {
            Visitor fast = new Visitor(String.format("%d", i), 50.0f, true);
            attraction.addVisitor(fast);
            fasts[i] = fast;
        }

        assertEquals(0, attraction.remainingTime(regulars[1]));
        assertEquals(0, attraction.remainingTime(fasts[7]));
        assertEquals(attraction.getDuration(), attraction.remainingTime(regulars[3]));
        assertEquals(attraction.getDuration(), attraction.remainingTime(fasts[15]));
        assertEquals(2f * attraction.getDuration(), attraction.remainingTime(regulars[8]));
        assertEquals(2f * attraction.getDuration(), attraction.remainingTime(fasts[20]));

        // Test Null Visitor
        assertThrows(IllegalArgumentException.class, () -> attraction.remainingTime(null));

        // Test Not in Line Visitor
        assertThrows(NoSuchElementException.class, () -> attraction.remainingTime(normalVisitor));
    }

    @Test
    public void testTick() {
        
        // Test negative tick and ticks that are not numbers
        assertThrows(IllegalArgumentException.class, () -> attraction.tick(-1f));
        assertThrows(IllegalArgumentException.class, () -> attraction.tick(Float.NaN));
        assertThrows(IllegalArgumentException.class,
            () -> attraction.tick(Float.POSITIVE_INFINITY));

        // Test clearing logic
        attraction.tick(1.0f);
        assertEquals(4.0f, attraction.getCurrDuration());
        assertTrue(attraction.getVisitors(false).isEmpty());
        assertTrue(attraction.getVisitors(true).isEmpty());

        // Test time progression logic
        attraction.tick(2.0f);
        assertEquals(2.0f, attraction.getCurrDuration());

        // Test time progression limiting logic
        attraction.tick(10.0f);
        assertEquals(0.0f, attraction.getCurrDuration());

        // Setup for next test
        attraction.getVisitors(false).clear();
        attraction.getVisitors(true).clear();
        for (int i = 0; i < 4; i++) {
            Visitor temp = new Visitor(String.format("%d", i), 10f, false);
            attraction.addVisitor(temp);
        }

        // Test tick waits for minimum visitors
        attraction.tick(1.0f);
        assertEquals(0f, attraction.getCurrDuration());

        // Test edge case of attraction accepting a single visitor
        singleAttraction.tick(3f);
        assertEquals(0f, singleAttraction.getCurrDuration());
        singleAttraction.addVisitor(normalVisitor);
        singleAttraction.tick(3f);
        assertEquals(2.0f, singleAttraction.getCurrDuration());
    }

    @Test
    public void testTickCarriesLeftoverTime() {

        // A round of 2.5 minutes ends halfway through a 1 minute tick
        Attraction ride = new Attraction("Spinner", 2, 2.5f);
        ride.setActive(true);
        assertTrue(ride.addVisitor(new Visitor("Rider 1", 100.0f)));
        assertTrue(ride.addVisitor(new Visitor("Rider 2", 100.0f)));
        ride.tick(1.0f);
        assertEquals(1.5f, ride.getCurrDuration());

        // The estimated wait is exactly the visitor's maximum
        Visitor patient = new Visitor("Patient", 1.5f);
        assertTrue(ride.addVisitor(patient));
        assertEquals(1.5f, ride.remainingTime(patient));
        ride.tick(1.0f);
        assertEquals(1, ride.getLineSize(false));

        // The round ends half a minute in, the visitor boards on time, and
        // the next round uses the other half minute
        ride.tick(1.0f);
        assertEquals(0, ride.getLineSize(false));
        assertEquals(2.0f, ride.getCurrDuration());
        assertEquals(1.5f, patient.getTimeWaited());

        // One long tick can run more than one round
        Attraction quick = new Attraction("Quick", 2, 2.0f);
        quick.setActive(true);
        for (int i = 0; i < 4; i++) {
            assertTrue(quick.addVisitor(new Visitor("Guest " + i, 100.0f)));
        }
        quick.tick(3.0f);
        assertEquals(0, quick.getLineSize(false));
        assertEquals(1.0f, quick.getCurrDuration());
    }

    @Test
    public void testStatistics() {
        Attraction ride = new Attraction("Drop", 2, 5.0f);
        ride.setActive(true);

        // Nothing has happened yet
        assertEquals(0, ride.getTotalRiders());
        assertEquals(0.0f, ride.getAverageWait());
        assertEquals(0, ride.getPeakLineLength());
        assertEquals(0, ride.getVisitorsGaveUp());

        Visitor first = new Visitor("First", 100.0f);
        Visitor second = new Visitor("Second", 100.0f);
        Visitor third = new Visitor("Third", 100.0f);
        assertTrue(ride.addVisitor(first));
        assertTrue(ride.addVisitor(second));
        assertTrue(ride.addVisitor(third));
        assertEquals(3, ride.getPeakLineLength());
        assertEquals(Visitor.Status.WAITING, third.getStatus());
        assertEquals("Drop", third.getAttractionName());

        // Two board right away, and the third boards after waiting 5 minutes
        ride.tick(1.0f);
        assertEquals(2, ride.getTotalRiders());
        assertEquals(Visitor.Status.RODE, first.getStatus());
        ride.tick(4.0f);
        ride.tick(1.0f);
        assertEquals(3, ride.getTotalRiders());
        assertEquals(Visitor.Status.RODE, third.getStatus());
        assertEquals(5.0f / 3, ride.getAverageWait(), 0.001f);

        // Fast pass visitors push a regular visitor past their maximum wait
        Visitor impatient = new Visitor("Impatient", 4.0f);
        assertTrue(ride.addVisitor(impatient));
        Visitor fast = new Visitor("Fast", 100.0f, true);
        assertTrue(ride.addVisitor(fast));
        assertTrue(ride.addVisitor(new Visitor("Fast 2", 100.0f, true)));
        ride.tick(1.0f);
        assertEquals(1, ride.getVisitorsGaveUp());
        assertEquals(Visitor.Status.GAVE_UP, impatient.getStatus());
        assertEquals(3, ride.getPeakLineLength());

        // The statistics the view shows have the same values
        Statistic[] stats = ride.getStatistics();
        assertEquals(4, stats.length);
        assertEquals("Total riders", stats[0].getName());
        assertEquals(3.0f, stats[0].getValue());
        assertEquals(5.0f / 3, stats[1].getValue(), 0.001f);
        assertEquals(3.0f, stats[2].getValue());
        assertEquals(1.0f, stats[3].getValue());

        // Closing the ride sends the rest of the line away without counting
        // them as giving up
        ride.setActive(false);
        assertEquals(Visitor.Status.NOT_IN_LINE, fast.getStatus());
        assertEquals(1, ride.getVisitorsGaveUp());
    }

    @Test
    public void testRidersNeeded() {

        // A ride with 4 seats needs 2 riders to start a round
        Attraction ride = new Attraction("Coaster", 4, 5.0f);
        ride.setActive(true);
        assertEquals(1, ride.ridersNeeded(false));
        assertEquals(1, ride.ridersNeeded(true));

        Visitor first = new Visitor("First", 10.0f);
        assertTrue(ride.addVisitor(first));
        assertEquals(1, ride.ridersNeeded(first));
        assertEquals(0, ride.ridersNeeded(false));
        assertEquals(0, ride.ridersNeeded(true));

        Visitor second = new Visitor("Second", 10.0f, true);
        assertTrue(ride.addVisitor(second));
        assertEquals(0, ride.ridersNeeded(first));
        assertEquals(0, ride.ridersNeeded(second));

        // 3 regular and 1 fast pass rider fill the first round, so the last
        // regular rider is left alone for the next round
        Visitor last = null;
        for (int i = 0; i < 3; i++) {
            last = new Visitor("Extra " + i, 50.0f);
            assertTrue(ride.addVisitor(last));
        }
        assertEquals(0, ride.ridersNeeded(first));
        assertEquals(1, ride.ridersNeeded(last));

        // A full first round needs no one else
        assertEquals(0, attraction.ridersNeeded(firstNormalVisitor));

        // A ride with 1 seat can always start
        assertEquals(0, singleAttraction.ridersNeeded(false));

        // Test Null Visitor & Not in Line Visitor
        assertThrows(IllegalArgumentException.class, () -> ride.ridersNeeded(null));
        assertThrows(NoSuchElementException.class, () -> ride.ridersNeeded(normalVisitor));
    }

    @Test
    public void testTickAddsTimeWaited() {
        Attraction ride = new Attraction("Coaster", 4, 5.0f);
        ride.setActive(true);

        // Time waited starts over when a visitor joins a line
        Visitor waiting = new Visitor("Waiting", 10.0f);
        waiting.addTimeWaited(3.0f);
        assertTrue(ride.addVisitor(waiting));
        assertEquals(0.0f, waiting.getTimeWaited());

        // Visitors in line gain the time from each tick
        ride.tick(1.0f);
        ride.tick(0.5f);
        assertEquals(1.5f, waiting.getTimeWaited());

        // Visitors who board stop gaining time
        Visitor rider = new Visitor("Rider", 10.0f);
        assertTrue(singleAttraction.addVisitor(rider));
        singleAttraction.tick(1.0f);
        assertEquals(0, singleAttraction.getLineSize(false));
        assertEquals(0.0f, rider.getTimeWaited());
    }

    @Test
    public void testVisitorLeavesWhenRideCannotStart() {

        // A ride with 4 seats needs 2 riders, so a visitor alone never boards
        Attraction ride = new Attraction("Coaster", 4, 5.0f);
        ride.setActive(true);
        Visitor alone = new Visitor("Alone", 2.0f);
        assertTrue(ride.addVisitor(alone));
        assertEquals(0f, ride.remainingTime(alone));
        assertEquals(1, ride.ridersNeeded(alone));

        // The visitor stays until they have waited their maximum
        ride.tick(1.0f);
        assertEquals(1, ride.getLineSize(false));
        ride.tick(1.0f);
        assertEquals(0, ride.getLineSize(false));
        assertEquals(0f, ride.getCurrDuration());
    }

    @Test
    public void testVisitorLeavesWhenPushedBack() {
        Attraction ride = new Attraction("Drop", 2, 5.0f);
        ride.setActive(true);
        assertTrue(ride.addVisitor(new Visitor("Rider 1", 100.0f)));
        assertTrue(ride.addVisitor(new Visitor("Rider 2", 100.0f)));
        ride.tick(1.0f);
        assertEquals(4.0f, ride.getCurrDuration());

        Visitor regular = new Visitor("Regular", 5.0f);
        assertTrue(ride.addVisitor(regular));
        assertEquals(4.0f, ride.remainingTime(regular));

        // Fast pass visitors board first, so the regular visitor's wait grows
        // past their maximum of 5 minutes
        for (int i = 0; i < 4; i++) {
            assertTrue(ride.addVisitor(new Visitor("Fast " + i, 100.0f, true)));
        }
        assertEquals(14.0f, ride.remainingTime(regular));

        // Only the regular visitor gives up
        ride.tick(0.5f);
        assertEquals(0, ride.getLineSize(false));
        assertEquals(4, ride.getLineSize(true));
    }

    @Test
    public void testVisitorBoardsWhenWaitEqualsMax() {
        Attraction ride = new Attraction("Drop", 2, 5.0f);
        ride.setActive(true);
        assertTrue(ride.addVisitor(new Visitor("Rider 1", 100.0f)));
        assertTrue(ride.addVisitor(new Visitor("Rider 2", 100.0f)));
        ride.tick(1.0f);

        // The estimated wait is exactly the visitor's maximum
        Visitor patient = new Visitor("Patient", 4.0f);
        assertTrue(ride.addVisitor(patient));
        assertEquals(4.0f, ride.remainingTime(patient));
        for (int i = 0; i < 4; i++) {
            ride.tick(1.0f);
            assertEquals(1, ride.getLineSize(false));
        }

        // The ride is free again, so the visitor boards instead of leaving
        ride.tick(1.0f);
        assertEquals(0, ride.getLineSize(false));
        assertEquals(4.0f, ride.getCurrDuration());
    }
}
