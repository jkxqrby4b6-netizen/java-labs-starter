package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class StackTest {
    @Test 
    void emptyTest() {
        Stack<String> testStack = new Stack<String>();
        assertTrue(testStack.isEmpty());
        assertEquals(0, testStack.size());

    }
    
    
}
