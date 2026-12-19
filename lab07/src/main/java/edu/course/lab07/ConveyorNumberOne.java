package edu.course.lab07;
import java.util.Comparator;
import java.util.List;
public class ConveyorNumberOne {
    public List<String> myConveyor (List<String> baseData) {
        return baseData.stream().filter(s -> !s.isEmpty()).map(s -> s.toUpperCase()).sorted(Comparator.comparingInt((String s) -> s.length()).thenComparing(Comparator.naturalOrder())).toList();
    }           
}
