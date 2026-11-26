package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class TaskFileLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void loadsValidTasksAndSkipsHeaderAndBlankLines() throws IOException {
        Path file = tempDir.resolve("tasks.csv");
        String content = String.join(
                System.lineSeparator(),
                "id;title;category;estimatedHours;status",
                "",
                "T-1;Setup repo;Infra;4;OPEN",
                "   ",
                "T-2;Write tests;QA;6;IN_PROGRESS"
        );
        Files.writeString(file, content, StandardCharsets.UTF_8);

        TaskFileLoader loader = new TaskFileLoader();
        LoadResult result = loader.load(file);

        ProjectTask[] tasks = result.getTasks();
        ValidationError[] errors = result.getErrors();

        assertEquals(2, tasks.length);
        assertEquals(0, errors.length);

        assertEquals("T-1", tasks[0].getId());
        assertEquals("Setup repo", tasks[0].getTitle());
        assertEquals("Infra", tasks[0].getCategory());
        assertEquals(4, tasks[0].getEstimatedHours());
        assertEquals(TaskStatus.OPEN, tasks[0].getStatus());

        assertEquals("T-2", tasks[1].getId());
        assertEquals("Write tests", tasks[1].getTitle());
        assertEquals("QA", tasks[1].getCategory());
        assertEquals(6, tasks[1].getEstimatedHours());
        assertEquals(TaskStatus.IN_PROGRESS, tasks[1].getStatus());
    }

    @Test
    void collectsValidationErrorsForInvalidRowsWithoutStoppingValidOnes() throws IOException {
        Path file = tempDir.resolve("mixed.csv");
        String content = String.join(
                System.lineSeparator(),
                "T-1;Valid task;Backend;3;DONE",
                "T-2;Only three;Backend",
                "T-3; ;Backend;2;OPEN",
                "T-4;Bad hours;Backend;notANumber;OPEN",
                "T-5;Zero hours;Backend;0;OPEN",
                "T-6;Bad status;Backend;5;UNKNOWN_STATUS",
                "T-7;Second valid;Frontend;8;OPEN"
        );
        Files.writeString(file, content, StandardCharsets.UTF_8);

        TaskFileLoader loader = new TaskFileLoader();
        LoadResult result = loader.load(file);

        ProjectTask[] tasks = result.getTasks();
        ValidationError[] errors = result.getErrors();

        assertEquals(2, tasks.length);
        assertEquals("T-1", tasks[0].getId());
        assertEquals("T-7", tasks[1].getId());

        assertEquals(5, errors.length);

        assertEquals(2, errors[0].getLineNumber());
        assertEquals("line", errors[0].getField());

        assertEquals(3, errors[1].getLineNumber());
        assertEquals("title", errors[1].getField());

        assertEquals(4, errors[2].getLineNumber());
        assertEquals("estimatedHours", errors[2].getField());

        assertEquals(5, errors[3].getLineNumber());
        assertEquals("estimatedHours", errors[3].getField());

        assertEquals(6, errors[4].getLineNumber());
        assertEquals("status", errors[4].getField());
    }

    @Test
    void throwsDataLoadingExceptionWhenFileDoesNotExist() {
        Path missingFile = tempDir.resolve("missing.csv");
        TaskFileLoader loader = new TaskFileLoader();

        try {
            loader.load(missingFile);
            fail("Expected DataLoadingException to be thrown");
        } catch (DataLoadingException ex) {
            assertNotNull(ex.getMessage());
            assertTrue(ex.getMessage().contains("missing.csv"));
            assertNotNull(ex.getCause());
            assertTrue(ex.getCause() instanceof IOException);
        }
    }
}