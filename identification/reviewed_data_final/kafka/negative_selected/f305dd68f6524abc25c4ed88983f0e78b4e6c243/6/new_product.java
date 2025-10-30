    protected void flushState() {
        log.trace("Flushing state and producer");
        super.flushState();
        recordCollector.flush();
    }