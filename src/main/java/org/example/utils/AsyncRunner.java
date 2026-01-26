package org.example.utils;

import javafx.concurrent.Task;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class AsyncRunner {

    public static <T> void run(
            Supplier<T> backgroundWork,
            Consumer<T> onSuccess,
            Consumer<Throwable> onFailure
    ) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() {
                return backgroundWork.get();
            }
        };

        task.setOnSucceeded(e -> onSuccess.accept(task.getValue()));
        task.setOnFailed(e -> onFailure.accept(task.getException()));

        Thread t = new Thread(task, "async-runner");
        t.setDaemon(true);
        t.start();
    }
}

