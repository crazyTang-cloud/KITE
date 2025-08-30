    public void addRT(String applicationName, String interfaceName, String methodName, String group, String version, Long responseTime) {
        stats.addRT(applicationName, interfaceName, methodName, group, version, responseTime);
    }