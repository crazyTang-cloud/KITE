    public void theWorkerShouldCancelAnInProgressTask() {
        TaskId id = TaskId.generateTaskId();
        AtomicInteger counter = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(1);

        Task inProgressTask = () -> {
            await(latch);
            counter.incrementAndGet();
            return Task.Result.COMPLETED;
        };

        TaskWithId taskWithId = new TaskWithId(id, inProgressTask);
        TaskExecutionDetails executionDetails = TaskExecutionDetails.from(inProgressTask, id);
        ConcurrentHashMap<TaskId, TaskExecutionDetails> idToDetails = new ConcurrentHashMap<>();
        idToDetails.put(id, executionDetails);

        worker.executeTask(taskWithId, updateDetails(idToDetails, id)).cache();

        worker.cancelTask(id, updateDetails(idToDetails, id));
        assertThat(idToDetails.get(id).getStatus()).isIn(TaskManager.Status.CANCELLED, TaskManager.Status.CANCEL_REQUESTED);

        assertThat(counter.get()).isEqualTo(0);

        awaitUntilTaskHasStatus(idToDetails, id, TaskManager.Status.CANCELLED);
        assertThat(idToDetails.get(id).getStatus()).isEqualTo(TaskManager.Status.CANCELLED);
    }