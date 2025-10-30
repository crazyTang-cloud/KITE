    public <T extends Event> boolean removeEventListener(
            EventType<T> eventType, EventListener<? super T> listener)
    {
        return listeners.removeEventListener(eventType, listener);
    }