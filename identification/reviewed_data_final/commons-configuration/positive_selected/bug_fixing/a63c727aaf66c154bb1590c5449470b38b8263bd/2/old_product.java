    public synchronized BasicConfigurationBuilder<T> addConfigurationListener(
            ConfigurationListener l)
    {
        configListeners.add(l);
        fetchEventSource().addConfigurationListener(l);
        return this;
    }