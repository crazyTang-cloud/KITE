    public synchronized <E extends Event> BasicConfigurationBuilder<T> addConfigurationListener(
            EventType<E> eventType, EventListener<? super E> listener)
    {
        configListeners.addEventListener(eventType, listener);
        fetchEventSource().addEventListener(eventType, listener);
        return this;
    }