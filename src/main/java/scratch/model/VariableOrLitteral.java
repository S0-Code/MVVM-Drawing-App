package scratch.model;

public interface VariableOrLitteral {
    void setValue(int value);
    boolean isValid(int min, int max);
    void resolve();
}
