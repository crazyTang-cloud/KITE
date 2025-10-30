    Mono<Task.Result> fixMessageInconsistencies() {
        return Flux.concat(
            fixMessageIdInconsistencies(),
            fixImapUidInconsistencies())
            .reduce(Task.Result.COMPLETED, Task::combine);
    }