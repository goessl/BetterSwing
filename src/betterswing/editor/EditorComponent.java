package betterswing.editor;

public interface EditorComponent<T> {
    void setEditable(boolean editable);
    boolean isDirty();
    T get() throws InvalidInputException;
    void set(T value);
}
