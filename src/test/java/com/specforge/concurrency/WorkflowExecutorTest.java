package com.specforge.concurrency;

import org.junit.jupiter.api.Test;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
class WorkflowExecutorTest {

    @Test
    void shouldRejectTaskWhenQueueIsFull()
            throws InterruptedException {

        ThreadPoolTaskExecutor executor =
                new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(5);

        executor.setRejectedExecutionHandler(
                new ThreadPoolExecutor.AbortPolicy()
        );

        executor.initialize();

        CountDownLatch workerStarted =
                new CountDownLatch(1);

        CountDownLatch releaseWorker =
                new CountDownLatch(1);

        try {

            executor.execute(() -> {
                workerStarted.countDown();
                try {

                    releaseWorker.await();

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();
                }
            });
            // Confirm worker has actually started
            assertTrue(
                    workerStarted.await(
                            2, TimeUnit.SECONDS
                    )
            );
            // Fill the five available queue positions
            for (int i = 0; i < 5; i++) {

                executor.execute(() -> {});
            }
            // Seventh task must be rejected

            assertThrows(
                    TaskRejectedException.class,
                    () -> executor.execute(() -> {})
            );

        } finally {

            releaseWorker.countDown();

            executor.shutdown();
        }
    }
}