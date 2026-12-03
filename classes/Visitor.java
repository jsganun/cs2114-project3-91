package classes;

public class Visitor {

    /**
     * Where a visitor is in their visit.
     */
    public enum Status {
        /** In the park but not in any line. */
        NOT_IN_LINE,
        /** Waiting in an attraction's line. */
        WAITING,
        /** Boarded the attraction they waited for. */
        RODE,
        /** Left the line because the wait ran past their maximum. */
        GAVE_UP
    }

    private static int nextId = 0;
    private final int id;
    private final String name;
    private final float maxWaitTime;
    private final boolean fastPass;
    private float timeWaited;
    private Status status = Status.NOT_IN_LINE;
    private String attractionName;

    public Visitor(String name, float maxWaitTime) {
        this(name, maxWaitTime, false);
    }

    /**
     * Creates a visitor with a unique ID.
     *
     * @param name the visitor's name
     * @param maxWaitTime the longest the visitor will wait, in minutes
     * @param fastPass {@code true} if the visitor has a fast pass
     * @throws IllegalArgumentException if {@code name} is blank or
     *         {@code maxWaitTime} is not a positive number
     */
    public Visitor(String name, float maxWaitTime, boolean fastPass) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (!Float.isFinite(maxWaitTime) || maxWaitTime <= 0f) {
            throw new IllegalArgumentException("Max wait time must be positive");
        }

        this.id = nextId++;
        this.name = name;
        this.maxWaitTime = maxWaitTime;
        this.fastPass = fastPass;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public float getMaxWaitTime() {
        return maxWaitTime;
    }

    public boolean getFastPass() {
        return fastPass;
    }

    /**
     * Returns how long this visitor has waited in their current line.
     *
     * @return the time this visitor has waited, in minutes
     */
    public float getTimeWaited() {
        return timeWaited;
    }

    /**
     * Adds time to how long this visitor has waited in their current line.
     *
     * @param minutes the time to add, in minutes
     * @throws IllegalArgumentException if {@code minutes} is negative or not
     *         a number
     */
    public void addTimeWaited(float minutes) {
        if (!Float.isFinite(minutes) || minutes < 0f) {
            throw new IllegalArgumentException("Minutes must not be negative");
        }
        timeWaited += minutes;
    }

    /**
     * Sets how long this visitor has waited back to zero, for when they join
     * a new line.
     */
    public void resetTimeWaited() {
        timeWaited = 0f;
    }

    /**
     * Returns where this visitor is in their visit.
     *
     * @return this visitor's status
     */
    public Status getStatus() {
        return status;
    }

    /**
     * Returns the name of the attraction this visitor last joined the line
     * for.
     *
     * @return the attraction's name, or {@code null} if this visitor has not
     *         joined a line
     */
    public String getAttractionName() {
        return attractionName;
    }

    /**
     * Marks this visitor as waiting in an attraction's line. Their time
     * waited starts over at zero.
     *
     * @param attraction the name of the attraction whose line they joined
     * @throws IllegalArgumentException if {@code attraction} is blank
     */
    public void joinLine(String attraction) {
        if (attraction == null || attraction.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name cannot be blank");
        }
        attractionName = attraction;
        status = Status.WAITING;
        resetTimeWaited();
    }

    /**
     * Marks this visitor as having boarded the attraction they waited for.
     */
    public void board() {
        status = Status.RODE;
    }

    /**
     * Marks this visitor as having left the line because the wait ran past
     * their maximum.
     */
    public void giveUp() {
        status = Status.GAVE_UP;
    }

    /**
     * Marks this visitor as no longer in a line, such as when the attraction
     * closes.
     */
    public void leaveLine() {
        status = Status.NOT_IN_LINE;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public boolean equals(Object obj){
        if (obj == this){
            return true;
        }
        if (!(obj instanceof Visitor)){
            return false;
        }
        Visitor visitor = (Visitor) obj;
        if (this.getId() == visitor.getId() && this.getName().equals(visitor.getName()) 
            && Float.compare(this.getMaxWaitTime(), visitor.getMaxWaitTime()) == 0){
                return true;
            }
            return false;
    }
}
