package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskFileLoaderTest {

    @TempDir
    Path tempDir;

    private final TaskFileLoader loader = new TaskFileLoader();

    // 1. Корректный файл
    @Test
    void shouldLoadValidFile() throws IOException {
        Path file = tempDir.resolve("valid.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;READY",
                "T-102;Fix login bug;frontend;4;IN_PROGRESS"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(2, result.getItems().size());
        assertTrue(result.getErrors().isEmpty());

        ProjectTask first = result.getItems().get(0);
        assertEquals("T-101", first.getId());
        assertEquals("Prepare release", first.getTitle());
        assertEquals("backend", first.getCategory());
        assertEquals(8, first.getEstimatedHours());
        assertEquals(TaskStatus.READY, first.getStatus());
    }

    // 2. Кириллица или другой Unicode-текст
    @Test
    void shouldSupportCyrillicAndUnicodeText() throws IOException {
        Path file = tempDir.resolve("unicode.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-201;Настроить сборку проекта;инфраструктура;6;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(1, result.getItems().size());
        assertTrue(result.getErrors().isEmpty());
        assertEquals("Настроить сборку проекта", result.getItems().get(0).getTitle());
        assertEquals("инфраструктура", result.getItems().get(0).getCategory());
    }

    // 3. Пустое поле
    @Test
    void shouldRecordErrorWhenFieldIsEmpty() throws IOException {
        Path file = tempDir.resolve("empty_field.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;;backend;8;READY",
                "T-102;Valid title;   ;5;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getItems().isEmpty());
        assertEquals(2, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals(3, result.getErrors().get(1).getLineNumber());
    }

    // 4. Неправильное число и предметные ограничения
    @Test
    void shouldRecordErrorOnInvalidNumber() throws IOException {
        Path file = tempDir.resolve("bad_number.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;eight;READY",
                "T-102;Negative hours;backend;-5;READY",
                "T-103;Zero hours;backend;0;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getItems().isEmpty());
        assertEquals(3, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals(3, result.getErrors().get(1).getLineNumber());
        assertEquals(4, result.getErrors().get(2).getLineNumber());
    }

    // 5. Неизвестный статус
    @Test
    void shouldRecordErrorOnUnknownStatus() throws IOException {
        Path file = tempDir.resolve("unknown_status.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;UNKNOWN_STATUS"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getItems().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
    }

    // 6. Неправильное число столбцов
    @Test
    void shouldRecordErrorOnWrongColumnCount() throws IOException {
        Path file = tempDir.resolve("wrong_columns.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8",
                "T-102;Extra column;backend;8;READY;EXTRA"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getItems().isEmpty());
        assertEquals(2, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals(3, result.getErrors().get(1).getLineNumber());
    }

    // 7. Корректные и ошибочные строки вместе
    @Test
    void shouldKeepValidItemsAndCollectErrorsTogether() throws IOException {
        Path file = tempDir.resolve("mixed.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;READY",
                "T-102;Broken hours;backend;abc;READY",
                "T-103;Write docs;qa;3;DONE",
                "T-104;Bad status;qa;2;INVALID"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(2, result.getItems().size());
        assertEquals("T-101", result.getItems().get(0).getId());
        assertEquals("T-103", result.getItems().get(1).getId());

        assertEquals(2, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals(5, result.getErrors().get(1).getLineNumber());
    }

    // 8. Отсутствующий файл (ошибка источника с сохранением cause)
    @Test
    void shouldThrowDataLoadingExceptionWhenFileDoesNotExist() {
        Path missingFile = tempDir.resolve("non_existent.csv");

        DataLoadingException ex = assertThrows(
                DataLoadingException.class,
                () -> loader.load(missingFile)
        );

        assertNotNull(ex.getCause());
        assertInstanceOf(IOException.class, ex.getCause());
    }

    // Контракт: пропуск пустых строк
    @Test
    void shouldIgnoreBlankLines() throws IOException {
        Path file = tempDir.resolve("blank_lines.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "",
                "T-101;Prepare release;backend;8;READY",
                "   "
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(1, result.getItems().size());
        assertTrue(result.getErrors().isEmpty());
    }

    // Контракт: проверка некорректного заголовка
    @Test
    void shouldRejectInvalidHeader() throws IOException {
        Path file = tempDir.resolve("bad_header.csv");
        Files.write(file, List.of(
                "wrong;header;columns;here;now",
                "T-101;Prepare release;backend;8;READY"
        ), StandardCharsets.UTF_8);

        assertThrows(RuntimeException.class, () -> loader.load(file));
    }

    // Доп. часть: разделитель ';' внутри двойных кавычек
    @Test
    void shouldSupportQuotedFieldsWithSemicolonInside() throws IOException {
        Path file = tempDir.resolve("quoted_semicolon.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-301;\"Prepare; release; v1.0\";backend;8;READY",
                "T-302;\"Fix; bug\";\"core; frontend\";4;IN_PROGRESS"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(2, result.getItems().size());
        assertTrue(result.getErrors().isEmpty());

        assertEquals("Prepare; release; v1.0", result.getItems().get(0).getTitle());
        assertEquals("Fix; bug", result.getItems().get(1).getTitle());
        assertEquals("core; frontend", result.getItems().get(1).getCategory());
    }

    // Доп. часть: экранированные двойные кавычки ("") внутри поля
    @Test
    void shouldSupportEscapedQuotesInsideQuotedField() throws IOException {
        Path file = tempDir.resolve("escaped_quotes.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-303;\"Task \"\"Alpha\"\"; beta\";backend;5;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(1, result.getItems().size());
        assertTrue(result.getErrors().isEmpty());
        assertEquals("Task \"Alpha\"; beta", result.getItems().get(0).getTitle());
    }

    // Доп. часть: незакрытая кавычка или символы после закрывающей кавычки
    @Test
    void shouldRecordErrorOnUnclosedOrMalformedQuotes() throws IOException {
        Path file = tempDir.resolve("malformed_quotes.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-304;\"Unclosed quote;backend;8;READY",
                "T-305;\"Quote\"extra;backend;8;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getItems().isEmpty());
        assertEquals(2, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals(3, result.getErrors().get(1).getLineNumber());
    }
}