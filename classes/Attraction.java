package classes;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Represents an attraction at a theme park.
 * @author Jonathan Ganun (jsganun)
 * @version 11/14/2026
 */
public class Attraction {

    // Fast Visitors : Normal Visitors to board ride
    private static final int FAST_TO_NORMAL_RATIO = 3;

    // Capacity / MIN_CAPACITY_TO_BEGIN = Visitors required to start a round
    private static final int MIN_CAPACITY_TO_BEGIN = 2;

    // Leeway when comparing times, so float rounding does not send a visitor
    // out of line when their wait exactly matches their maximum.
    private static final float TIME_TOLERANCE = 0.001f;

    private static int currId = 0;

    private final int id;
    private final String name;
    private boolean active;
    private final int capacity;
    private final float duration;
    private float currDuration;
    private final Dequeue<Visitor> visitors = new Dequeue<>();
    private final Dequeue<Visitor> fastVisitors = new Dequeue<>();

    // Statistics since this attraction was created
    private int totalRiders;
    private float totalRiderWait;
    private int peakLineLength;
    private int visitorsGaveUp;

    /**
     * Creates an attraction with a unique ID and the specified name, capacity,
     * and ride duration.
     *
     * @param name the attraction name
     * @param capacity the number of visitors served in each round
     * @param duration the duration of one round
     * @throws IllegalArgumentException if {@code name} is blank,
     *         {@code capacity} is not positive, or {@code duration} is not a
     *         positive number
     */
    public Attraction(String name, int capacity, float duration) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        if (!Float.isFinite(duration) || duration <= 0f) {
            throw new IllegalArgumentException("Duration must be positive");
        }

        id = currId++;
        this.name = name;
        this.capacity = capacity;
        this.duration = duration;
    }

    /**
     * Returns this attraction's unique ID.
     *
     * @return this attraction's ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns this attraction's name.
     *
     * @return this attraction's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns whether this attraction is active.
     *
     * @return {@code true} if this attraction is active; otherwise,
     *         {@code false}
     */
    public boolean getActive() {
        return active;
    }

    /**
     * Returns the number of visitors this attraction serves in each round.
     *
     * @return this attraction's capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Returns the duration of one round at this attraction.
     *
     * @return the duration of one round
     */
    public float getDuration() {
        return duration;
    }

    /**
     * Returns the elapsed duration of the current round.
     *
     * @return the current round's elapsed duration
     */
    public float getCurrDuration() {
        return currDuration;
    }

    /**
     * Returns the visitor line for this attraction.
     *
     * @return this attraction's visitor line
     */
    public Dequeue<Visitor> getVisitors(boolean fast) {
        return fast ? fastVisitors : visitors;
    }

    /**
     * Returns the number of visitors waiting in this attraction's line.
     *
     * @return the number of visitors in line
     */
    public int getLineSize(boolean fast) {
        return fast ? fastVisitors.size() : visitors.size();
    }

    /**
     * Returns how many visitors have boarded this attraction.
     *
     * @return the total number of riders
     */
    public int getTotalRiders() {
        return totalRiders;
    }

    /**
     * Returns the average time riders waited in line before boarding.
     *
     * @return the average wait in minutes, or 0 if no one has ridden yet
     */
    public float getAverageWait() {
        if (totalRiders == 0) {
            return 0f;
        }
        return totalRiderWait / totalRiders;
    }

    /**
     * Returns the most visitors that have waited in both lines at once.
     *
     * @return the longest the line has been
     */
    public int getPeakLineLength() {
        return peakLineLength;
    }

    /**
     * Returns how many visitors left the line because the wait ran past
     * their maximum.
     *
     * @return the number of visitors who gave up
     */
    public int getVisitorsGaveUp() {
        return visitorsGaveUp;
    }

    /**
     * Returns this attraction's statistics, each with a name the view can
     * show.
     *
     * @return the total riders, average wait, longest line, and visitors who
     *         gave up
     */
    public Statistic[] getStatistics() {
        return new Statistic[] {
            new Statistic("Total riders", totalRiders),
            new Statistic("Average wait (minutes)", getAverageWait()),
            new Statistic("Longest line", peakLineLength),
            new Statistic("Visitors who gave up", visitorsGaveUp),
        };
    }

    /**
     * Sets whether this attraction is active. Closing it sends everyone in
     * line away.
     *
     * @param state {@code true} to activate this attraction; {@code false} to
     *        deactivate it
     */
    public void setActive(boolean state) {
        if (active != state) {
            active = state;
            if (!active) {
                for (Visitor visitor : visitors) {
                    visitor.leaveLine();
                }
                for (Visitor visitor : fastVisitors) {
                    visitor.leaveLine();
                }
                visitors.clear();
                fastVisitors.clear();
                currDuration = 0f;
            }
        }
    }

    /**
     * Adds a visitor to the end of the line if their maximum wait time is at
     * least the estimated wait time and the attraction is active. The
     * visitor's time waited starts over at zero.
     *
     * @param visitor the visitor to add
     * @return {@code true} if the visitor was added; otherwise, {@code false}
     * @throws IllegalArgumentException if {@code visitor} is {@code null}
     */
    public boolean addVisitor(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException();
        }

        if (!active) {
            return false;
        }

        if (remainingTime(visitor.getFastPass()) > visitor.getMaxWaitTime()) {
            return false;
        }
        else {
            visitor.joinLine(name);
            getVisitors(visitor.getFastPass()).add(visitor);
            peakLineLength = Math.max(peakLineLength,
                visitors.size() + fastVisitors.size());
            return true;
        }
    }

    /**
     * Removes and returns the visitor at the front of the line.
     *
     * @param fast which line to remove a visitor from
     * @return the visitor removed from the front of the line
     * @throws NoSuchElementException if the line is empty
     */
    public Visitor removeVisitor(boolean fast) {
        return getVisitors(fast).remove();
    }

    /**
     * Estimates the number of rounds remaining for a hypothetical visitor
     * positioned at the very end of the line.
     *
     * @param fast does the hypothetical visitor have a fast pass?
     * @return the estimated number of rounds before that visitor is served
     */
    public int remainingRounds(boolean fast) {
        int pos = getLineSize(fast);
        int regularSize = getLineSize(false);
        int fastSize = getLineSize(true);
        if (fast) fastSize++;
        else regularSize++;

        return remainingRoundsFromPosition(pos, fast, regularSize, fastSize);
    }

    /**
     * Estimates the number of rounds remaining before the specified visitor is
     * served.
     *
     * @param visitor the visitor whose position to estimate
     * @return the estimated number of rounds before the visitor is served
     * @throws IllegalArgumentException if the visitor is null
     * @throws NoSuchElementException if the visitor is not in this attraction's
     *         line
     */
    public int remainingRounds(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Visitor cannot be null");
        }

        int index = getVisitors(visitor.getFastPass()).find(visitor);
        if (index == -1) {
            throw new NoSuchElementException();
        }

        return remainingRoundsFromPosition(
            index, 
            visitor.getFastPass(), 
            getLineSize(false), 
            getLineSize(true)
        );
    }

    /**
     * Estimates the remaining wait time for a hypothetical visitor positioned
     * at the very end of the line.
     *
     * @param fast does the hypothetical visitor have a fast pass?
     * @return the estimated wait time
     */
    public float remainingTime(boolean fast) {
        int pos = getLineSize(fast);
        int regularSize = getLineSize(false);
        int fastSize = getLineSize(true);
        if (fast) fastSize++;
        else regularSize++;

        return remainingTimeFromPosition(pos, fast, regularSize, fastSize);
    }

    /**
     * Estimates the remaining wait time for the specified visitor.
     *
     * @param visitor the visitor whose wait time to estimate
     * @return the estimated wait time
     * @throws IllegalArgumentException if the visitor is null
     * @throws NoSuchElementException if the visitor is not in this attraction's
     *         line
     */
    public float remainingTime(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Visitor cannot be null");
        }

        int pos = getVisitors(visitor.getFastPass()).find(visitor);
        int regularSize = getLineSize(false);
        int fastSize = getLineSize(true);
        if (pos == -1) {
            throw new NoSuchElementException();
        }
        
        return remainingTimeFromPosition(
            pos,
            visitor.getFastPass(),
            regularSize,
            fastSize
        );
    }

    /**
     * Returns how many more visitors must join before the round that would
     * carry a hypothetical visitor at the very end of the line can start. A
     * round only starts when at least half of the seats would be filled, so
     * the wait estimate only holds once this many more visitors have joined.
     *
     * @param fast does the hypothetical visitor have a fast pass?
     * @return the number of visitors still needed, or 0 if none are needed
     */
    public int ridersNeeded(boolean fast) {
        int pos = getLineSize(fast);
        int regularSize = getLineSize(false);
        int fastSize = getLineSize(true);
        if (fast) fastSize++;
        else regularSize++;

        return ridersNeededFromPosition(pos, fast, regularSize, fastSize);
    }

    /**
     * Returns how many more visitors must join before the round that would
     * carry the specified visitor can start.
     *
     * @param visitor the visitor whose round to check
     * @return the number of visitors still needed, or 0 if none are needed
     * @throws IllegalArgumentException if the visitor is null
     * @throws NoSuchElementException if the visitor is not in this attraction's
     *         line
     */
    public int ridersNeeded(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Visitor cannot be null");
        }

        int pos = getVisitors(visitor.getFastPass()).find(visitor);
        if (pos == -1) {
            throw new NoSuchElementException();
        }

        return ridersNeededFromPosition(
            pos,
            visitor.getFastPass(),
            getLineSize(false),
            getLineSize(true)
        );
    }

    /**
     * Used to simulate the logic of the attraction
     * 
     * @param delta the amount of time since last tick.
     * @throws IllegalArgumentException if the passed delta < 0 or is not a
     *         finite number
     */
    public void tick(float delta) {

        // Throw an error if delta isn't a finite number greater or equal to 0
        if (!Float.isFinite(delta) || delta < 0f) {
            throw new IllegalArgumentException("Delta must be not be a negative number");
        }

        // Do not process if not active
        if (!active) {
            return;
        }

        // A round can end partway through a tick. The time left over goes to
        // the next round instead of being lost, so rides keep to their length.
        float timeLeft = delta;
        do {
            boardIfReady();

            // Run the ride until the round ends or the tick runs out
            float step = timeLeft;
            if (currDuration > 0) {
                step = Math.min(timeLeft, currDuration);
                currDuration -= step;
            }
            timeLeft -= step;

            // Everyone still in line waited through this step
            for (Visitor visitor : visitors) {
                visitor.addTimeWaited(step);
            }
            for (Visitor visitor : fastVisitors) {
                visitor.addTimeWaited(step);
            }

            removeTimedOutVisitors(false);
            removeTimedOutVisitors(true);
        }
        while (timeLeft > 0);
    }

    /**
     * Starts a round if the ride is free and enough visitors are waiting,
     * boarding the fast pass share first.
     */
    private void boardIfReady() {
        // Don't start the ride until there is at least half of the capacity waiting.
        int total = visitors.size() + fastVisitors.size();
        if (currDuration == 0 && total >= minRidersToStart()) {
            int[] boards = getBoardingCounts(visitors.size(), fastVisitors.size());
            for (int i = 0; i < boards[0]; i++) {
                recordRider(visitors.remove());
            }
            for (int i = 0; i < boards[1]; i++) {
                recordRider(fastVisitors.remove());
            }
            currDuration = duration;
        }
    }

    /**
     * Marks a visitor as boarded and counts them and their wait in this
     * attraction's statistics.
     *
     * @param visitor the visitor who boarded
     */
    private void recordRider(Visitor visitor) {
        visitor.board();
        totalRiders++;
        totalRiderWait += visitor.getTimeWaited();
    }

    /**
     * Removes visitors who would wait longer than their maximum wait time.
     *
     * @param fast {@code true} to clean the fast-pass line; otherwise, the
     *        regular line
     */
    private void removeTimedOutVisitors(boolean fast) {
        Iterator<Visitor> iterator = getVisitors(fast).iterator();
        while (iterator.hasNext()) {
            Visitor visitor = iterator.next();
            if (hasTimedOut(visitor)) {
                iterator.remove();
                visitor.giveUp();
                visitorsGaveUp++;
            }
        }
    }

    /**
     * Decides whether a visitor in line gives up. A visitor gives up when the
     * time they have already waited plus their estimated wait is longer than
     * their maximum wait. If their round cannot start until more visitors
     * join, their real wait is unknown, so they give up once they have waited
     * their maximum.
     *
     * @param visitor a visitor in one of this attraction's lines
     * @return {@code true} if the visitor should leave the line
     */
    private boolean hasTimedOut(Visitor visitor) {
        float waited = visitor.getTimeWaited();
        float max = visitor.getMaxWaitTime();

        if (ridersNeeded(visitor) > 0 && waited >= max - TIME_TOLERANCE) {
            return true;
        }
        return waited + remainingTime(visitor) > max + TIME_TOLERANCE;
    }

    /**
     * Returns the fewest visitors that must be waiting before a round can
     * start: half of the capacity, but always at least one.
     *
     * @return the number of visitors needed to start a round
     */
    private int minRidersToStart() {
        return Math.max(1, capacity / MIN_CAPACITY_TO_BEGIN);
    }

    /**
     * Calculates how many from both the regular and fast line can board a round
     * 
     * @param regularSize the size of the regular line
     * @param fastSize the size of the fast line
     * @return [regular, fast pass] visitors that should board the attraction
     */
    private int[] getBoardingCounts(int regularSize, int fastSize) {

        // Case: Total visitors waiting <= capacity
        if (regularSize + fastSize <= capacity) {
            return new int[] {regularSize, fastSize};
        }

        // Calculate the required amount of regulars and fasts to maintain ratio
        int requiredRegulars = capacity / (FAST_TO_NORMAL_RATIO + 1);
        int requiredFasts = (capacity * FAST_TO_NORMAL_RATIO) / (FAST_TO_NORMAL_RATIO + 1);

        // Add an extra required fast if both don't add up due to integer math
        if (requiredRegulars + requiredFasts < capacity) {
            requiredFasts++;
        }

        // Case: Not enough regulars to fill ratio
        if (regularSize < requiredRegulars) {
            return new int[] {regularSize, capacity - regularSize};
        }

        // Case: Not enough fasts to fill ratio
        if (fastSize < requiredFasts) {
            return new int[] {capacity - fastSize, fastSize};
        }

        // Case: Enough of regulars and fasts to fill ratio
        return new int[] {requiredRegulars, requiredFasts};
    }

    /**
     * Calculates how many rounds it will take before a visitor at a position can board
     * 
     * @param pos the position of the visitor
     * @param fast does the visitor have a fast pass
     * @param regularSize the size of the regular line
     * @param fastSize the size of the fast pass line
     * @return the number of rounds the visitor will need to wait to board
     */
    private int remainingRoundsFromPosition(
        int pos,
        boolean fast,
        int regularSize,
        int fastSize
    )
    {
        return simulateBoarding(pos, fast, regularSize, fastSize)[0];
    }

    /**
     * Calculates how many more visitors must join before the round that
     * carries a visitor at a position can start
     *
     * @param pos the position of the visitor
     * @param fast does the visitor have a fast pass
     * @param regularSize the size of the regular line
     * @param fastSize the size of the fast pass line
     * @return the number of visitors still needed, or 0 if none are needed
     */
    private int ridersNeededFromPosition(
        int pos,
        boolean fast,
        int regularSize,
        int fastSize
    )
    {
        int waiting = simulateBoarding(pos, fast, regularSize, fastSize)[1];
        return Math.max(0, minRidersToStart() - waiting);
    }

    /**
     * Runs the boarding rounds ahead, assuming no one joins or leaves, until
     * the visitor at a position boards
     *
     * @param pos the position of the visitor
     * @param fast does the visitor have a fast pass
     * @param regularSize the size of the regular line
     * @param fastSize the size of the fast pass line
     * @return [rounds before the visitor boards, visitors waiting in both
     *         lines when that round boards]
     */
    private int[] simulateBoarding(
        int pos,
        boolean fast,
        int regularSize,
        int fastSize
    )
    {
        int rounds = currDuration > 0 ? 1 : 0;

        while (true) {
            int[] boarding = getBoardingCounts(regularSize, fastSize);
            int boardingAmount = boarding[fast ? 1 : 0];
            if (pos < boardingAmount) {
                return new int[] {rounds, regularSize + fastSize};
            }

            pos -= boardingAmount;
            regularSize -= boarding[0];
            fastSize -= boarding[1];
            rounds++;
        }
    }

    /**
     * Calculates how much time it will take before a visitor at a position can board
     * 
     * @param pos the position of the visitor
     * @param fast does the visitor have a fast pass
     * @param regularSize the size of the regular line
     * @param fastSize the size of the fast pass line
     * @return the amount of time the visitor must wait before boarding
     */
    private float remainingTimeFromPosition(
        int pos, 
        boolean fast, 
        int regularSize, 
        int fastSize
    )
    {
        int rounds = remainingRoundsFromPosition(pos, fast, regularSize, fastSize);
        if (currDuration > 0) {
            return currDuration + (rounds - 1) * duration;
        }
        return rounds * duration;
    }
}
