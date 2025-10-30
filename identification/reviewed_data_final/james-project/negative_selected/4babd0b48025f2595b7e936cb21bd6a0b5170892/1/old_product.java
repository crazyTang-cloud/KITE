    Mono<Result> fixMailboxInconsistencies(Context context) {
        assertValidVersion();
        return Flux.merge(
                processMailboxDaoInconsistencies(context),
                processMailboxPathDaoInconsistencies(context))
            .reduce(Result.COMPLETED, Task::combine);
    }