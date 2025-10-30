    public <T> T getDefaultPlugin(Class<T> pluginType) {
        if (pluginType == InstantiatorProvider.class) {
            // the implementation class is not configured via map so that we can reduce duplication
            // (ensure that we are adapting the currently configured default implementation for
            // InstantiatorProvider2)
            String className = DEFAULT_PLUGINS.get(InstantiatorProvider2.class.getName());
            return pluginType.cast(
                    new InstantiatorProvider2Adapter(
                            create(InstantiatorProvider2.class, className)));
        } else {
            String className = DEFAULT_PLUGINS.get(pluginType.getName());
            return create(pluginType, className);
        }
    }