package scratch.model;

public class Variable implements VariableOrLitteral {

    private final String name;
    private int value;

    public Variable(String name) {
        this(name, 0);
    }

    public Variable(String name, int value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public int getStoredValue() {
        return value;
    }

    public void setStoredValue(int value) {
        this.value = value;
    }

    @Override
    public int resolve() {
        return value;
    }

    @Override
    public boolean isValid(int min, int max) {
        return name != null && !name.trim().isEmpty();
    }

    @Override
    public String asText() {
        return name;
    }

    @Override
    public VariableOrLitteral copy() {
        return this;
    }

    @Override
    public String toString() {
        return name;
    }
}