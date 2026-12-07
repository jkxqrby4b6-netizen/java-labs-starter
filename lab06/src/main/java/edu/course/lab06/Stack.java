package edu.course.lab06;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.NoSuchElementException;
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
    public T peek() {
        if (myList.isEmpty()) {
            throw new NoSuchElementException("empty");
        }
        return myList.get(myList.size()-1);
    }
    public T pop() {
        if (myList.isEmpty()) {
            throw new NoSuchElementException("empty");
        }
        return myList.remove(myList.size()-1);
    }
}
