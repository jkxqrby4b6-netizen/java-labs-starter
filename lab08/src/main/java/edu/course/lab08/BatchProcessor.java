package edu.course.lab08;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
public final class BatchProcessor<T, R> { 
    public List<TaskResult<R>> processSequentially(List<T> inputs, TaskFunction<T, R> function) { 
        List<TaskResult<R>> results = new ArrayList<TaskResult<R>>(); //лежат ссылки на объекты класса таскрез типа р
        for (int i = 0; i < inputs.size(); i++) { 
            T item = inputs.get(i);
        try {
            R value = function.apply(item);//переменная в которую кладем результат ССЫЛКУ метода apply класса-реализации function (из T в R или ошибку) ()
            results.add(TaskResult.success(i, value)); 
        } catch (Exception error) {
            results.add(TaskResult.failure(i, error));
        }
    }
    return results;
    }
    public List<TaskResult<R>> processConcurrently(List<T> inputs, TaskFunction<T, R> function, ExecutorService executor) throws InterruptedException {
        List<Future<R>> futures = new ArrayList<Future<R>>(); //переменная с объектом анон класса который реализ интерфейс 
        for (int i = 0; i < inputs.size(); i++) { // для каждого элемента входного списка достаем значение гетом если в состоянии оно готово
            final T item = inputs.get(i);  
            Callable<R> task = new Callable<R>() { // для каждого элемента создаем анон класс-реализацию коллабл типа р; 
                @Override
                public R call() throws Exception { // call вернет значение типа R или ошибку
                    return function.apply(item); //apply вернет нужный тип 
                }
            };
        Future<R> future = executor.submit(task); 
        futures.add(future); 
    }
// сначала создается таск  потом он отдается в сабмит потом поток пула вызывает колл 
    List<TaskResult<R>> results = new ArrayList<TaskResult<R>>();
    for (int i = 0; i < futures.size(); i++) {
        Future<R> future = futures.get(i);
        try {
            R value = future.get();
            results.add(TaskResult.success(i, value));
        } catch (ExecutionException error) {
            Throwable rawCause = error.getCause();
            Exception cause;
            if (rawCause instanceof Exception) {
                cause = (Exception) rawCause;
            } else {
                cause = error;
            }
            results.add(TaskResult.failure(i, cause));
        } catch (InterruptedException error) {
            for (int j = i; j < futures.size(); j++) {
                futures.get(j).cancel(true);
            }
            Thread.currentThread().interrupt();
            throw error;
        }
    }

    return results;
}
}