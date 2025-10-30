    public Mono<Task.Result> executeTask(TaskWithId taskWithId) {
            return Mono
                .using(
                    acquireSemaphore(taskWithId, listener),
                    executeWithSemaphore(taskWithId, listener),
                    Semaphore::release);

    }