    public synchronized BasicConfigurationBuilder<T> removeErrorListener(
            ConfigurationErrorListener l)
    {
        errorListeners.remove(l);
        fetchEventSource().removeErrorListener(l);
        return this;
    }