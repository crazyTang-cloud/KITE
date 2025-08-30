    public void increaseTotalRequests(String applicationName, Invocation invocation) {
        increaseAndPublishEvent(applicationName, RequestEvent.Type.TOTAL, invocation);
    }