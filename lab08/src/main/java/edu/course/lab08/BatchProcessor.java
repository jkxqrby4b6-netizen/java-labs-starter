package edu.course.lab08;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
public final class BatchProcessor<T, R> { 
    public List<TaskResult<R>> processSequentially(List<T> inputs, TaskFunction<T, R> function) { // метод 1 с обычным прогоном и записью по порядку
        List<TaskResult<R>> results = new ArrayList<TaskResult<R>>(); //лежат ссылки на объекты класса таскрез типа р
        for (int i = 0; i < inputs.size(); i++) { // обычный цикл для получения 
            T item = inputs.get(i); // выполняем просто в порядке цикла и сразу кладем, будет дольше
        try {
            R value = function.apply(item);//переменная в которую кладем результат метода apply класса-реализации function (из T в R или ошибку) ()
            results.add(TaskResult.success(i, value)); //эррор на нулл
        } catch (Exception error) { // иначе валью на нулл эррор = наш эррор
            results.add(TaskResult.failure(i, error));
        }
    }
    return results; 
    }
    public List<TaskResult<R>> processConcurrently(List<T> inputs, TaskFunction<T, R> function, ExecutorService executor) throws InterruptedException { //метод 2, сначала запись и выполнение, потом запись в порядке поступления??
        List<Future<R>> futures = new ArrayList<Future<R>>(); //переменная с объектом анон класса который реализ интерфейс 
        for (int i = 0; i < inputs.size(); i++) { // для каждого элемента входного списка достаем значение 
            final T item = inputs.get(i);  //шеуь получает ссылку и создает таск для каждого потом
            Callable<R> task = new Callable<R>() { // для каждого элемента создаем анон класс-реализацию коллабл типа р; нужен чтобы можно было работать с итем тк колл не принимает аргументов
                @Override
                public R call() throws Exception { // свободный поток вызывает call после пула и возврата ссылки 
                    return function.apply(item); //вызываем для каждого apply который вернет нужный тип 
                }
            };
        Future<R> future = executor.submit(task); //после таска создаем футуре таск отправляем в пул и сразу получаем ссылку обратно
        //абс класс abstractexecutorservice из пакета concurrent реализует часть методов executorservice в тч submit
//  а newFixedThreadPool внутри себя вызывает threadpoolexecutor который является наследником абстрактного класса выше
// и при этом доопределяет оставшиеся методы интерфейса (например shutdown который отрубает потоки после трай)
        futures.add(future); //добавляем в конец полученный future типа r
    } 
    List<TaskResult<R>> results = new ArrayList<TaskResult<R>>();
    for (int i = 0; i < futures.size(); i++) { // 2 цикл чтобы вывести все в порядке входа а не выполнения
        Future<R> future = futures.get(i); //гет достает футуретаск для и-того элемента футурес, что помогает брать в нужном порядке а не в порядке заверш
        try {
            R value = future.get(); //смотрит на состояние. когда готов записывает ссылку в р
            results.add(TaskResult.success(i, value)); //если состояние успешно заверш то сюда
        } catch (ExecutionException error) { //иначе сюда (если в поле аутсом футуретаска ошибка и состояние eexceptional а не прерванный поток)
            Throwable rawCause = error.getCause();
            Exception cause;
            if (rawCause instanceof Exception) { 
                cause = (Exception) rawCause;
            } else {
                cause = error;
            }
            results.add(TaskResult.failure(i, cause));
        } catch (InterruptedException error) { // прерван не рассчет а сам поток 
            for (int j = i; j < futures.size(); j++) {
                futures.get(j).cancel(true); 
            }
            Thread.currentThread().interrupt(); 
            throw error; //не failure потому чтоэто остановка всего вызова поэтому сразу завершаем цикл и  кидаем интеруптед эксепшен 
        }
    }

    return results;
}
}