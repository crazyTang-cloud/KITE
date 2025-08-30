    public static Properties getProperties(Set<ClassLoader> classLoaders) {
        String path = System.getProperty(CommonConstants.DUBBO_PROPERTIES_KEY);
        if (path == null || path.length() == 0) {
            path = System.getenv(CommonConstants.DUBBO_PROPERTIES_KEY);
            if (path == null || path.length() == 0) {
                path = CommonConstants.DEFAULT_DUBBO_PROPERTIES;
            }
        }
        return ConfigUtils.loadProperties(classLoaders, path, false, true);
    }