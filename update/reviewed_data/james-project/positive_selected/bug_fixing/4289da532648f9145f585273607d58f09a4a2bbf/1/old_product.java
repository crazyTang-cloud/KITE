    public Mono<Task.Result> executeTask(TaskWithId taskWithId, Listener listener) {
            return Mono
                .using(
                    acquireSemaphore(taskWithId, listener),
                    executeWithSemaphore(taskWithId, listener),
                    Semaphore::release);

    }