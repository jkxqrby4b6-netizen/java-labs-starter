package edu.course.lab06;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.List;
public class MyRepository<ID, T> implements Repository<ID, T> {
    private final Map<ID, T> myData = new LinkedHashMap<>();
    @Override 
    public void save(ID id, T item){
        Objects.requireNonNull(item, "Not null!!!");
        Objects.requireNonNull(id, "Null ID!!!");
        myData.put(id, item);
    }
    @Override
    public Optional<T> findById(ID id) {
        Objects.requireNonNull(id, "Null ID");
        return Optional.ofNullable(myData.get(id));
    }
    @Override 
    public List<T> findAll() {
        List<T> allresults = new ArrayList<>();
        for (T item : myData.values()) {
            allresults.add(item);
        }
        return allresults;
    }
    @Override
    public boolean existsById(ID id) {
        Objects.requireNonNull(id, "Null ID");
        return myData.containsKey(id);   
    }
    @Override 
    public boolean deleteById(ID id) {
        Objects.requireNonNull(id, "Null ID");
        return myData.remove(id) != null;
    }
    @Override 
    public int count() {
        return myData.size();
    }
}
