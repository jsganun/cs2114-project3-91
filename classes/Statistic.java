package classes;

public class Statistic {
    private final String name;
    private float value;

    /**
     * Creates a named statistic.
     *
     * @param name what the statistic measures
     * @param value the statistic's starting value
     * @throws IllegalArgumentException if {@code name} is blank or
     *         {@code value} is negative or not a number
     */
    public Statistic(String name, float value) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (!Float.isFinite(value) || value < 0) {
            throw new IllegalArgumentException("Value must not be negative");
        }
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public float getValue() {
        return value;
    }

    public void setValue(float value) {
        if (Float.isFinite(value) && value >= 0){
            this.value = value;
        }
    }
}
