    public void cancelTask(TaskId id, Consumer<TaskExecutionDetailsUpdater> updateDetails) {
        Optional.ofNullable(idToFuture.remove(id))
            .ifPresent(future -> {
                requestCancellation(updateDetails, future);
                waitUntilFutureIsCancelled(future).blockFirst();
                effectivelyCancelled(updateDetails);
            });
    }