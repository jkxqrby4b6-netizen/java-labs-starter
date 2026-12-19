package edu.course.lab07;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
class ConveyorNumberOneTest {
    @Test
    void firsttest() {
        List<String> firsttest = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> firstcopy = new ArrayList<>(firsttest);
        ConveyorNumberOne forfirts = new ConveyorNumberOne();
        List<String> result = forfirts.myConveyor(firsttest);
        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(firstcopy, firsttest);
    }
}
