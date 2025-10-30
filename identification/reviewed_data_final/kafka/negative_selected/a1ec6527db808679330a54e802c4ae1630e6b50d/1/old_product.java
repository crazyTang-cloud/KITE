    public synchronized void shutdown() {
        log.info("{} Informed to shut down", logPrefix);
        setState(State.PENDING_SHUTDOWN);
    }