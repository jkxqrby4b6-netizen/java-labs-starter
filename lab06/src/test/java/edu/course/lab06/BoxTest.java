package edu.course.lab06;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
public class BoxTest {
    @Test 
    void shouldReadString() {
        Box<String> stringTest = new Box<String>("проверка");
        String myValue = stringTest.get();
        assertEquals("проверка", myValue);
        stringTest.set("новое");
        String mysecValue = stringTest.get();
        assertEquals("новое", mysecValue);
        //stringTest.set(0212);
    }
    @Test
    void shouldReadInt() {
        Box<Integer> intTest = new Box<Integer>();
        assertNull(intTest.get());
        intTest.set(1712);
        Integer myIntTest = intTest.get();
        assertEquals(1712, myIntTest);
        
    }
    
}
