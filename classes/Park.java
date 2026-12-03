package classes;

public class Park {
    public static final int MAX_ATTRACTIONS = 10;
    public static final int MAX_VISITORS = 500;

    // Limits on new attractions and visitors. The menu uses these too, so
    // these are the only copy of the rules.
    public static final int MIN_CAPACITY = 1;
    public static final int MAX_CAPACITY = 100;
    public static final float MAX_DURATION = 1000f;
    public static final float MAX_WAIT_TIME = 1000f;

    // Time passes in steps of at most TIME_STEP minutes, so visitors who
    // give up leave the line close to the minute they reach their limit.
    private static final float TIME_STEP = 1f;

    // Arriving visitors cycle through these maximum waits, and every
    // FAST_PASS_EVERY-th one has a fast pass. Fixed values keep runs repeatable.
    private static final float[] ARRIVAL_MAX_WAITS = {10f, 20f, 30f};
    private static final int FAST_PASS_EVERY = 4;

    // Leeway for float rounding when checking if an arrival is due
    private static final float TIME_TOLERANCE = 0.001f;

    private boolean active;
    private final Attraction[] attractions;
    private final Visitor[] visitors;
    private final float arrivalInterval;
    private float timeSinceArrival;
    private int arrivals;

    /**
     * Creates a closed park where visitors only arrive when they are added.
     */
    public Park() {
        this(0f);
    }

    /**
     * Creates a closed park where a new visitor arrives on their own every
     * {@code arrivalInterval} minutes while the park is open.
     *
     * @param arrivalInterval minutes between arriving visitors, or 0 for no
     *        arrivals
     * @throws IllegalArgumentException if {@code arrivalInterval} is negative
     *         or not a number
     */
    public Park(float arrivalInterval) {
        if (!Float.isFinite(arrivalInterval) || arrivalInterval < 0f){
            throw new IllegalArgumentException("Arrival interval must not be negative");
        }
        attractions = new Attraction[MAX_ATTRACTIONS];
        visitors = new Visitor[MAX_VISITORS];
        this.arrivalInterval = arrivalInterval;
    }

    public boolean getActive() {
        return active;
    }

    /**
     * Returns the minutes between visitors arriving on their own.
     *
     * @return the arrival interval, or 0 if visitors do not arrive on their
     *         own
     */
    public float getArrivalInterval() {
        return arrivalInterval;
    }

    public Attraction[] getAttractions() {
        return attractions.clone();
    }

    public Visitor[] getVisitors() {
        return visitors.clone();
    }

    /**
     * Opens or closes the park.
     *
     * @param state {@code true} to open the park; {@code false} to close it
     * @return {@code true} if the park changed state; {@code false} if it was
     *         already open or closed
     */
    public boolean setActive(boolean state) {
        if (active == state){
            return false;
        }
        active = state;
        timeSinceArrival = 0f;
        return true;
    }

    /**
     * Passes time in the park. Every attraction runs, and while the park is
     * open a new visitor arrives every arrival interval and joins the open
     * attraction with the shortest wait.
     *
     * @param minutes the time to pass, in minutes
     * @return the number of visitors who arrived
     * @throws IllegalArgumentException if {@code minutes} is negative or not
     *         a number
     */
    public int tick(float minutes) {
        if (!Float.isFinite(minutes) || minutes < 0f){
            throw new IllegalArgumentException("Minutes must not be negative");
        }

        int arrived = 0;
        float timeLeft = minutes;
        while (timeLeft > 0f){
            float step = Math.min(TIME_STEP, timeLeft);
            for (Attraction attraction : attractions){
                if (attraction != null){
                    attraction.tick(step);
                }
            }

            if (active && arrivalInterval > 0f){
                timeSinceArrival += step;
                while (timeSinceArrival >= arrivalInterval - TIME_TOLERANCE){
                    timeSinceArrival -= arrivalInterval;
                    if (arrive()){
                        arrived++;
                    }
                }
            }
            timeLeft -= step;
        }
        return arrived;
    }

    /**
     * Brings in one new visitor and puts them in the line of the open
     * attraction with the shortest wait. No one arrives if no attraction is
     * open or the park is full.
     *
     * @return {@code true} if a visitor arrived
     */
    private boolean arrive() {
        boolean fastPass = (arrivals + 1) % FAST_PASS_EVERY == 0;

        Attraction shortest = null;
        for (Attraction attraction : attractions){
            if (attraction != null && attraction.getActive()
                && (shortest == null
                    || attraction.remainingTime(fastPass) < shortest.remainingTime(fastPass))){
                shortest = attraction;
            }
        }
        if (shortest == null){
            return false;
        }

        float maxWait = ARRIVAL_MAX_WAITS[arrivals % ARRIVAL_MAX_WAITS.length];
        Visitor visitor = createVisitor("Guest " + (arrivals + 1), maxWait, fastPass);
        if (visitor == null){
            return false;
        }
        arrivals++;

        // The visitor stays in the park even if the wait is too long to join
        shortest.addVisitor(visitor);
        return true;
    }

    /**
     * Returns the attraction that has carried the most riders.
     *
     * @return the busiest attraction, or {@code null} if no one has ridden
     *         anything yet
     */
    public Attraction getBusiestAttraction() {
        Attraction busiest = null;
        for (Attraction attraction : attractions){
            if (attraction != null && attraction.getTotalRiders() > 0
                && (busiest == null
                    || attraction.getTotalRiders() > busiest.getTotalRiders())){
                busiest = attraction;
            }
        }
        return busiest;
    }

    /**
     * Adds an attraction to the park. The attraction is not added if the name
     * is blank or already used (ignoring case), the capacity is not between 1
     * and 100, the duration is not between 0 and 1000 minutes, or the park is
     * full.
     *
     * @param name the attraction's name
     * @param capacity the number of riders per round
     * @param duration the length of one round, in minutes
     * @return {@code true} if the attraction was added; otherwise,
     *         {@code false}
     */
    public boolean addAttraction(String name, int capacity, float duration) {
        if (name == null || name.trim().isEmpty()){
            return false;
        }
        if (findAttraction(name) != null){
            return false;
        }
        if (capacity < MIN_CAPACITY || capacity > MAX_CAPACITY){
            return false;
        }
        if (!Float.isFinite(duration) || duration <= 0 || duration > MAX_DURATION){
            return false;
        }
        Attraction meep = new Attraction(name, capacity, duration);
        for (int i = 0; i < attractions.length; i++){
            if (attractions[i] == null){
                attractions[i] = meep;
                return true;
            }
        }
        return false;

    }

    /**
     * Finds the attraction with the specified name. Names match if they are
     * the same after ignoring case and surrounding spaces, which is the rule
     * addAttraction uses to reject duplicate names.
     *
     * @param name the name to look for
     * @return the attraction with that name, or {@code null} if there is none
     *         or the name is {@code null}
     */
    public Attraction findAttraction(String name) {
        if (name == null){
            return null;
        }
        for (int i = 0; i < attractions.length; i++){
            if (attractions[i] != null
                && attractions[i].getName().trim().equalsIgnoreCase(name.trim())){
                return attractions[i];
            }
        }
        return null;
    }

    /**
     * Removes an attraction from the park. It is closed first, so anyone in
     * its line is sent away.
     *
     * @param id the ID of the attraction to remove
     * @return {@code true} if the attraction was removed; otherwise,
     *         {@code false}
     */
    public boolean removeAttraction(int id) {
        if (id < 0 ){
            return false;
        }
        for (int i = 0; i < attractions.length; i++){
            if (attractions[i] != null && attractions[i].getId()==id){
                attractions[i].setActive(false);
                for (int j = i; j < attractions.length-1; j++){
                    attractions[j] = attractions[j+1];
                }
                attractions[attractions.length - 1] = null;
                return true;
            }
            
        }
        return false;
    }

    /**
     * Adds a visitor without a fast pass to the park.
     *
     * @param name the visitor's name
     * @param maxWaitTime the longest the visitor will wait, in minutes
     * @return {@code true} if the visitor was added; otherwise, {@code false}
     */
    public boolean addVisitor(String name, float maxWaitTime) {
        return addVisitor(name, maxWaitTime, false);
    }

    /**
     * Adds a visitor to the park. The visitor is not added if the park is
     * closed, the name is blank, the maximum wait time is not between 0 and
     * 1000 minutes, or the park is full.
     *
     * @param name the visitor's name
     * @param maxWaitTime the longest the visitor will wait, in minutes
     * @param fastPass {@code true} if the visitor has a fast pass
     * @return {@code true} if the visitor was added; otherwise, {@code false}
     */
    public boolean addVisitor(String name, float maxWaitTime, boolean fastPass) {
        return createVisitor(name, maxWaitTime, fastPass) != null;
    }

    /**
     * Creates a visitor and puts them in the park, following the rules in
     * addVisitor.
     *
     * @param name the visitor's name
     * @param maxWaitTime the longest the visitor will wait, in minutes
     * @param fastPass {@code true} if the visitor has a fast pass
     * @return the new visitor, or {@code null} if they were not added
     */
    private Visitor createVisitor(String name, float maxWaitTime, boolean fastPass) {
        if (!active){
            return null;
        }
        if (name == null || name.trim().isEmpty()){
            return null;
        }
        if (!Float.isFinite(maxWaitTime) || maxWaitTime <= 0 || maxWaitTime > MAX_WAIT_TIME){
            return null;
        }
        for (int i = 0; i < visitors.length; i++){
            if (visitors[i] == null){
                visitors[i] = new Visitor(name, maxWaitTime, fastPass);
                return visitors[i];
            }
        }
        return null;
    }
    public boolean removeVisitor(int id) {
        if (id < 0 ){
            return false;
        }
        for (int i = 0; i < visitors.length; i++){
            if (visitors[i] != null && visitors[i].getId()==id){
                for (int j = i; j < visitors.length-1; j++){
                    visitors[j] = visitors[j+1];
                }
                visitors[visitors.length - 1] = null;
                return true;
            }
        }
        return false;
    }
}
