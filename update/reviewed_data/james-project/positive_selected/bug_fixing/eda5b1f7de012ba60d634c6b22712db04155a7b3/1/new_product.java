    public void cancelTask(TaskId id, Listener listener) {
        Optional.ofNullable(idToFuture.remove(id))
            .ifPresent(future -> {
                requestCancellation(future);
                waitUntilFutureIsCancelled(future).blockFirst();
                listener.cancelled();
            });
    }