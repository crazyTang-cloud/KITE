    public synchronized BasicConfigurationBuilder<T> addErrorListener(
            ConfigurationErrorListener l)
    {
        errorListeners.add(l);
        fetchEventSource().addErrorListener(l);
        return this;
    }