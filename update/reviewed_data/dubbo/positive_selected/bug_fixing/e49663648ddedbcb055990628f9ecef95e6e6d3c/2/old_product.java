    public void decreaseProcessingRequests(String interfaceName, String methodName, String group, String version) {
        doExecute(RequestEvent.Type.PROCESSING,statHandler-> {
            statHandler.decrease(interfaceName, methodName, group, version);
        });
    }