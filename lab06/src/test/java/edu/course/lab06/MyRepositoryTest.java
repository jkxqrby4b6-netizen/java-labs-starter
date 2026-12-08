package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MyRepositoryTest {

    private ProjectTask task(String id, String title, String category, TaskStatus status, int hours) {
        return new ProjectTask(id, title, category, status, hours);
    }

    @Test
    void saveAndFindByIdShouldStoreAndRetrieveItem() {
        Repository<String, ProjectTask> repo = new MyRepository<>();
        ProjectTask t1 = task("T-1", "Auth API", "Backend", TaskStatus.IN_PROGRESS, 6);

        repo.save(t1.getId(), t1);

        Optional<ProjectTask> found = repo.findById("T-1");
        assertTrue(found.isPresent());
        assertEquals(t1, found.get());
        assertEquals(1, repo.count());
        assertTrue(repo.existsById("T-1"));
    }

    @Test
    void saveWithExistingIdShouldOverwriteValueAndKeepInsertionOrder() {
        Repository<String, ProjectTask> repo = new MyRepository<>();
        ProjectTask t1Old = task("T-1", "Old title", "Backend", TaskStatus.TODO, 2);
        ProjectTask t2 = task("T-2", "UI layout", "Frontend", TaskStatus.TODO, 4);
        ProjectTask t1New = task("T-1", "New title", "Backend", TaskStatus.DONE, 5);

        repo.save(t1Old.getId(), t1Old);
        repo.save(t2.getId(), t2);
        repo.save(t1New.getId(), t1New);

        assertEquals(2, repo.count());
        assertEquals("New title", repo.findById("T-1").orElseThrow().getTitle());

        List<ProjectTask> all = repo.findAll();
        assertEquals(2, all.size());
        assertEquals("T-1", all.get(0).getId());
        assertEquals("T-2", all.get(1).getId());
    }

    @Test
    void findAllShouldPreserveOrderAndReturnDefensiveCopy() {
        Repository<String, ProjectTask> repo = new MyRepository<>();
        ProjectTask t1 = task("T-1", "First", "Backend", TaskStatus.TODO, 3);
        ProjectTask t2 = task("T-2", "Second", "Frontend", TaskStatus.IN_PROGRESS, 5);

        repo.save(t1.getId(), t1);
        repo.save(t2.getId(), t2);

        List<ProjectTask> firstCopy = repo.findAll();
        assertEquals(2, firstCopy.size());
        assertEquals(t1, firstCopy.get(0));
        assertEquals(t2, firstCopy.get(1));

        firstCopy.clear();

        List<ProjectTask> secondCopy = repo.findAll();
        assertNotSame(firstCopy, secondCopy);
        assertEquals(2, secondCopy.size());
        assertEquals(2, repo.count());
    }

    @Test
    void deleteByIdAndExistsByIdShouldHandlePresentAndMissingIds() {
        Repository<String, ProjectTask> repo = new MyRepository<>();
        ProjectTask t1 = task("T-1", "Auth API", "Backend", TaskStatus.TODO, 4);
        repo.save(t1.getId(), t1);

        assertTrue(repo.existsById("T-1"));
        assertFalse(repo.existsById("T-999"));
        assertFalse(repo.deleteById("T-999"));
        assertEquals(1, repo.count());

        assertTrue(repo.deleteById("T-1"));
        assertFalse(repo.existsById("T-1"));
        assertTrue(repo.findById("T-1").isEmpty());
        assertEquals(0, repo.count());
    }

    @Test
    void methodsShouldRejectNullArguments() {
        Repository<String, ProjectTask> repo = new MyRepository<>();
        ProjectTask t1 = task("T-1", "Auth API", "Backend", TaskStatus.TODO, 4);

        assertThrows(NullPointerException.class, () -> repo.save(null, t1));
        assertThrows(NullPointerException.class, () -> repo.save("T-1", null));
        assertThrows(NullPointerException.class, () -> repo.findById(null));
        assertThrows(NullPointerException.class, () -> repo.deleteById(null));
        assertThrows(NullPointerException.class, () -> repo.existsById(null));
    }
}