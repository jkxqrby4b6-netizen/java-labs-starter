package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
class StackTest {
    @Test 
    void emptyTest() {
        Stack<String> testStack = new Stack<String>();
        assertTrue(testStack.isEmpty());
        assertEquals(0, testStack.size());

    }
    @Test 
    void addTest() {
        Stack<String> sectest = new Stack<String>();
        sectest.push("val1");
        assertFalse(sectest.isEmpty());
        assertEquals(sectest.size(), 1);
        assertThrows(NullPointerException.class, () -> sectest.push(null));
    }
    
}
