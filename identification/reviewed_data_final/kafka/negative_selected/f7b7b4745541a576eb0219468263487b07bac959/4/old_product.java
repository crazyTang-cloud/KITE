    public void flushState() {
        super.flushState();
        recordCollector.flush();
    }