package scratch.model;

public interface Action {
     String displayName();
     String displayWithValue();
     void execute();
     Action copy();
}
