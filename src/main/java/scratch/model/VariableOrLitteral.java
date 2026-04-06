package scratch.model;

public interface VariableOrLitteral {
    String asText();
    boolean isValid(int min, int max);
    int resolve();
    VariableOrLitteral copy();
}
