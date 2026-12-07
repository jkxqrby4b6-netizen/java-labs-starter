package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.NoSuchElementException;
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
    @Test
    void peekTest() {
        Stack<String> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, () -> stack.peek());
        stack.push("val1");
        stack.push("val2");
        assertEquals("val2", stack.peek());
        assertEquals(2, stack.size());
    }
    @Test
    void popTest() {
    Stack<String> stack = new Stack<>();
    assertThrows(NoSuchElementException.class, () -> stack.pop());
    stack.push("val1");
    stack.push("val2");
    assertEquals("val2", stack.pop());
    assertEquals(1, stack.size());
    assertEquals("val1", stack.pop());
    assertEquals(0, stack.size());
    assertTrue(stack.isEmpty());
    assertThrows(NoSuchElementException.class, () -> stack.pop());
    }
}
