    void theWorkerShouldCancelAnInProgressTask() {
        TaskId id = TaskId.generateTaskId();
        AtomicInteger counter = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(1);

        Task inProgressTask = () -> {
            await(latch);
            counter.incrementAndGet();
            return Task.Result.COMPLETED;
        };

        TaskWithId taskWithId = new TaskWithId(id, inProgressTask);

        TaskManagerWorker.Listener listener = mock(TaskManagerWorker.Listener.class);

        worker.executeTask(taskWithId, listener).cache();

        worker.cancelTask(id, listener);

        verify(listener, atLeastOnce()).started();
        verify(listener, atLeastOnce()).cancelled();
        verifyNoMoreInteractions(listener);
    }