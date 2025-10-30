    void flushState() {
        log.trace("{} Flushing state and producer topology", logPrefix);
        super.flushState();
        recordCollector.flush();
    }