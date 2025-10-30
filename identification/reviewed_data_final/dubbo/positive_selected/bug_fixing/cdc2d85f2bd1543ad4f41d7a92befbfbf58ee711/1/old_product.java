    public void decreaseProcessingRequests(String applicationName, String interfaceName, String methodName,
                                           String group, String version) {
        doExecute(RequestEvent.Type.PROCESSING,statHandler-> {
            statHandler.decrease(applicationName, interfaceName, methodName, group, version);
        });
    }