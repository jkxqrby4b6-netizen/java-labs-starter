package edu.course.lab08;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
public class PreparatoryPart {
    public static List<Integer> runFirstPart() throws Exception { //
    Callable<Integer> task1 = new Callable<Integer>() {//переменная с объектом анон класса который реализ интерфейс 
        @Override
        public Integer call() { 
            return 10;
        }
    };
    Callable<Integer> task2 = new Callable<Integer>() {
        @Override
        public Integer call() {
            return 20;
        }
    };
    Callable<Integer> task3 = new Callable<Integer>() {
        @Override
        public Integer call() {
            return 30;
        }
    };
//абс класс abstractexecutorservice из пакета concurrent реализует часть методов executorservice в тч submit
//  а newFixedThreadPool внутри себя вызывает threadpoolexecutor который является наследником абстрактного класса выше
// и при этом доопределяет оставшиеся методы интерфейса (например shutdown который отрубает потоки после трай)
    ExecutorService myExecution  = Executors.newFixedThreadPool(2); // переменная, в которой ссылка пул, в котором 2 потока
    try {
        Future<Integer> future1 = myExecution.submit(task1); //сабмит отправ в пул, пул оборачивает в футуретаск (реализ футуре)
        Future<Integer> future2 = myExecution.submit(task2);
        Future<Integer> future3 = myExecution.submit(task3);
        Integer result1 = future1.get(); //смотрим внутрь ячейки футуретаск на состояние и как только готово крадем ссылку на интеджер
        Integer result2 = future2.get();
        Integer result3 = future3.get();
        List<Integer> results = new ArrayList<Integer>(); 
        results.add(result1); 
        results.add(result2);
        results.add(result3);
        return results;
    } finally {
        myExecution.shutdown(); //закрывает потоки в пуле независимо от результатов трая
    }
    }
}
