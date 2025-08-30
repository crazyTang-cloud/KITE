    public void increaseTotalRequests(String applicationName, String interfaceName, String methodName,
                                      String group, String version) {
        doExecute(RequestEvent.Type.TOTAL,statHandler-> {
            statHandler.increase(applicationName, interfaceName, methodName, group, version);
        });
    }