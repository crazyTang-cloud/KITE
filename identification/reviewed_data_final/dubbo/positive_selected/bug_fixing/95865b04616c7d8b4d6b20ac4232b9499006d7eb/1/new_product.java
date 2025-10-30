    public void received(TriRpcStatus status, Supplier<AppResponse> appResponse) {
        if (status.code != TriRpcStatus.Code.DEADLINE_EXCEEDED) {
            // decrease Time
            if (!timeoutTask.isCancelled()) {
                timeoutTask.cancel();
            }
        }
        if (getExecutor() != null) {
            getExecutor().execute(() -> doReceived(status, appResponse.get()));
        } else {
            doReceived(status, appResponse.get());
        }
    }