    public synchronized BasicConfigurationBuilder<T> removeConfigurationListener(
            ConfigurationListener l)
    {
        configListeners.remove(l);
        fetchEventSource().removeConfigurationListener(l);
        return this;
    }