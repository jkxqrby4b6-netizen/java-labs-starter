package edu.course.lab06;
import java.util.ArrayList;
import java.util.List;

public final class Stack<T> {
    private final List<T> myList = new ArrayList<>();
    public boolean isEmpty() {
        return myList.isEmpty();
    }
    public int size() {
        return myList.size();
    }

    
}
