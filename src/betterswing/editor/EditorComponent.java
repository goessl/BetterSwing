package betterswing.editor;

public interface EditorComponent<T> {
    void setEditable(boolean editable);
    default boolean isDirty() {
        return true;
    }
    T get() throws InvalidInputException;
    void set(T value);
}
