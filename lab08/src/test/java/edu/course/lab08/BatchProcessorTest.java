package edu.course.lab08;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class BatchProcessorTest {
@Test
public void testEmptyInput() throws Exception {
    BatchProcessor<String, Integer> processor = new BatchProcessor<String, Integer>();
    TaskFunction<String, Integer> lengthFunction = new TaskFunction<String, Integer>() {
        @Override
        public Integer apply(String input) {
            return input.length();
        }
    };

    List<String> empty = new ArrayList<String>();
    List<TaskResult<Integer>> seqResults = processor.processSequentially(empty, lengthFunction); //пустой список 
    Assertions.assertTrue(seqResults.isEmpty());

    ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
        List<TaskResult<Integer>> concResults = processor.processConcurrently(empty, lengthFunction, executor); //тоже пустой но с многопоточностью а не по порядку
        Assertions.assertTrue(concResults.isEmpty());
    } finally {
        executor.shutdown(); //закрываем тут а не в классе потому что и открывали тут. где отрыли там и закрыли
    }
}

@Test
public void testMultipleSuccessfulTasks() throws Exception {
    BatchProcessor<String, Integer> processor = new BatchProcessor<String, Integer>();
    TaskFunction<String, Integer> lengthFunction = new TaskFunction<String, Integer>() {
        @Override
        public Integer apply(String input) { //тоже переопределяем как в прошлом
            return input.length();
        }
    };

    List<String> inputs = new ArrayList<String>(); //тот самый входной ипнут 
    inputs.add("a");
    inputs.add("abcd");
    inputs.add("xy");

    ExecutorService executor = Executors.newFixedThreadPool(2); //делаем 2 потока
    try {
        List<TaskResult<Integer>> results = processor.processConcurrently(inputs, lengthFunction, executor); 
        Assertions.assertEquals(3, results.size());

        Assertions.assertTrue(results.get(0).isSuccess()); //успешное выполнение задачи с инд 0 без эрроров
        Assertions.assertEquals(0, results.get(0).index());
        Assertions.assertEquals(1, results.get(0).value()); 

        Assertions.assertTrue(results.get(1).isSuccess());
        Assertions.assertEquals(1, results.get(1).index());
        Assertions.assertEquals(4, results.get(1).value());

        Assertions.assertTrue(results.get(2).isSuccess());
        Assertions.assertEquals(2, results.get(2).index());
        Assertions.assertEquals(2, results.get(2).value());
    } finally {
        executor.shutdown();
    }
}

@Test
public void testOrderPreservedWhenSecondFinishesFirst() throws Exception { //
    BatchProcessor<String, String> processor = new BatchProcessor<String, String>();
    final CountDownLatch secondFinished = new CountDownLatch(1);

    TaskFunction<String, String> orderedFunction = new TaskFunction<String, String>() {
        @Override
        public String apply(String input) throws Exception {
            if ("first".equals(input)) {
                secondFinished.await();
                return "done-first";
            }
            secondFinished.countDown();
            return "done-second";
        }
    };

    List<String> inputs = new ArrayList<String>();
    inputs.add("first");
    inputs.add("second");

    ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
        List<TaskResult<String>> results = processor.processConcurrently(inputs, orderedFunction, executor);
        Assertions.assertEquals(2, results.size());
        Assertions.assertEquals(0, results.get(0).index());
        Assertions.assertEquals("done-first", results.get(0).value());
        Assertions.assertEquals(1, results.get(1).index());
        Assertions.assertEquals("done-second", results.get(1).value());
    } finally {
        executor.shutdown();
    }
}

@Test
public void testSingleFailureDoesNotDropOtherResults() throws Exception {
    BatchProcessor<String, Integer> processor = new BatchProcessor<String, Integer>();
    TaskFunction<String, Integer> parseFunction = new TaskFunction<String, Integer>() {
        @Override
        public Integer apply(String input) {return Integer.parseInt(input);
        }
    };

    List<String> inputs = new ArrayList<String>();
    inputs.add("10");
    inputs.add("bad");
    inputs.add("30");

    List<TaskResult<Integer>> seqResults = processor.processSequentially(inputs, parseFunction);
    Assertions.assertTrue(seqResults.get(0).isSuccess());
    Assertions.assertEquals(10, seqResults.get(0).value());
    Assertions.assertFalse(seqResults.get(1).isSuccess());
    Assertions.assertEquals(1, seqResults.get(1).index());
    Assertions.assertNotNull(seqResults.get(1).error());
    Assertions.assertTrue(seqResults.get(2).isSuccess());
    Assertions.assertEquals(30, seqResults.get(2).value());

    ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
        List<TaskResult<Integer>> concResults = processor.processConcurrently(inputs, parseFunction, executor);
        Assertions.assertTrue(concResults.get(0).isSuccess());
        Assertions.assertEquals(10, concResults.get(0).value());
        Assertions.assertFalse(concResults.get(1).isSuccess());
        Assertions.assertEquals(1, concResults.get(1).index());
        Assertions.assertNotNull(concResults.get(1).error());
        Assertions.assertTrue(concResults.get(2).isSuccess());
        Assertions.assertEquals(30, concResults.get(2).value());
    } finally {
        executor.shutdown();
    }
}

@Test
public void testInputListIsNotModified() throws Exception {
    BatchProcessor<String, Integer> processor = new BatchProcessor<String, Integer>();
    TaskFunction<String, Integer> lengthFunction = new TaskFunction<String, Integer>() {
        @Override
        public Integer apply(String input) {
            return input.length();
        }
    };

    List<String> backing = new ArrayList<String>();
    backing.add("one");
    backing.add("two");
    List<String> unmodifiable = Collections.unmodifiableList(backing);

    processor.processSequentially(unmodifiable, lengthFunction);

    ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
        processor.processConcurrently(unmodifiable, lengthFunction, executor);
    } finally {
        executor.shutdown();
    }

    Assertions.assertEquals(2, unmodifiable.size());
    Assertions.assertEquals("one", unmodifiable.get(0));
    Assertions.assertEquals("two", unmodifiable.get(1));
}

@Test
public void testCallerOwnsAndShutsDownExecutor() throws Exception {
    BatchProcessor<String, Integer> processor = new BatchProcessor<String, Integer>();
    TaskFunction<String, Integer> lengthFunction = new TaskFunction<String, Integer>() {
        @Override
        public Integer apply(String input) {
            return input.length();
        }
    };

    List<String> inputs = new ArrayList<String>();
    inputs.add("hello");

    ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
        processor.processConcurrently(inputs, lengthFunction, executor);
        Assertions.assertFalse(executor.isShutdown());
    } finally {
        executor.shutdown();
    }
    Assertions.assertTrue(executor.isShutdown());
}
//доп
@Test
public void testCancelsPendingFuturesOnInterruption() throws Exception {
    final BatchProcessor<String, String> processor = new BatchProcessor<String, String>();
    final CountDownLatch firstStarted = new CountDownLatch(1);
    final CountDownLatch blockForever = new CountDownLatch(1);
    final CountDownLatch interruptedFlag = new CountDownLatch(1);

    final TaskFunction<String, String> slowFunction = new TaskFunction<String, String>() {
        @Override
        public String apply(String input) throws Exception {
            firstStarted.countDown();
            blockForever.await();
            return input;
        }
    };

    final List<String> inputs = new ArrayList<String>();
    inputs.add("first");
    inputs.add("second");
    inputs.add("third");

    final ExecutorService executor = Executors.newFixedThreadPool(1);
    try {
        Thread caller = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    processor.processConcurrently(inputs, slowFunction, executor);
                } catch (InterruptedException e) {
                    interruptedFlag.countDown();
                }
            }
        });

        caller.start();
        firstStarted.await();
        caller.interrupt();
        caller.join();

        Assertions.assertEquals(0, interruptedFlag.getCount());
    } finally {
        blockForever.countDown();
        executor.shutdownNow();
    }
}

}
