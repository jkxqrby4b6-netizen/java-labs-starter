package edu.course.lab08;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
public class PreparatoryPartTest {
@Test
public void testAAAA() throws Exception {
    List<Integer> testList = new ArrayList<Integer>();
    testList.add(10);
    testList.add(20);
    testList.add(30);
    List<Integer> realList = PreparatoryPart.runFirstPart();
    Assertions.assertEquals(testList, realList);
    }
}
