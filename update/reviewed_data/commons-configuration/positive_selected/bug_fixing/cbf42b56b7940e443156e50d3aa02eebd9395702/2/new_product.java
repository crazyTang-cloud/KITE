    public synchronized <E extends Event> void addConfigurationListener(
            EventType<E> eventType, EventListener<? super E> listener)
    {
        configListeners.addEventListener(eventType, listener);
        fetchEventSource().addEventListener(eventType, listener);
    }