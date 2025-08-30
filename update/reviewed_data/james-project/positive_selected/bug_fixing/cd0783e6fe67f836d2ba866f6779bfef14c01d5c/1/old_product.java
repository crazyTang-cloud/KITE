    Mono<Task.Result> fixMessageInconsistencies(Context context) {
        return Flux.concat(
                fixInconsistenciesInMessageId(context),
                fixInconsistenciesInImapUid(context))
            .reduce(Task.Result.COMPLETED, Task::combine);
    }