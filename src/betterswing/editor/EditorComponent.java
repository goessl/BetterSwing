package betterswing.editor;

public interface EditorComponent<T> {
    void setEditable(boolean editable);
    void set(T element);
    T get() throws InvalidInputException;
}
