    public void decreaseProcessingRequests(String applicationName, Invocation invocation) {
        decreaseAndPublishEvent(applicationName,RequestEvent.Type.PROCESSING, invocation);
    }