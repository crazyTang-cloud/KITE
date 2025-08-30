    public synchronized <E extends Event> BasicConfigurationBuilder<T> removeConfigurationListener(
            EventType<E> eventType, EventListener<? super E> listener)
    {
        configListeners.removeEventListener(eventType, listener);
        fetchEventSource().removeEventListener(eventType, listener);
        return this;
    }