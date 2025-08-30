    public void addRT(String applicationName,Invocation invocation, Long responseTime) {
        this.eventMulticaster.publishEvent(stats.addRtAndRetrieveEvent(applicationName,invocation, responseTime));
    }