    public synchronized <E extends Event> void addConfigurationListener(
            EventType<E> eventType, EventListener<? super E> l)
    {
        super.addConfigurationListener(eventType, l);
        for (FileBasedConfigurationBuilder<T> b : getManagedBuilders().values())
        {
            b.addConfigurationListener(eventType, l);
        }
    }