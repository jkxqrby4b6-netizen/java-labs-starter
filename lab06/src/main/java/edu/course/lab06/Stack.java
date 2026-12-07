package edu.course.lab06;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Stack<T> {
    private final List<T> myList = new ArrayList<>();
    public boolean isEmpty() {
        return myList.isEmpty();
    }
    public int size() {
        return myList.size();
    }
    public void push(T value) {
        Objects.requireNonNull(value, "Should not be null");
        myList.add(value);
    }

    
}
