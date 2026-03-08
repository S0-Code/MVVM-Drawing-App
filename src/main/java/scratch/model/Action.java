package scratch.model;

public interface Action {
     String displayName();
     String displayWithValue();
    public void execute();
    Action copy();
}
