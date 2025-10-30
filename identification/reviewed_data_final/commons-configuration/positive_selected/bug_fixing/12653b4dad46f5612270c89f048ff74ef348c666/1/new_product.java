    public synchronized <E extends Event> BasicConfigurationBuilder<T> addConfigurationListener(
            EventType<E> eventType, EventListener<? super E> l)
    {
        super.addConfigurationListener(eventType, l);
        for (FileBasedConfigurationBuilder<T> b : getManagedBuilders().values())
        {
            b.addConfigurationListener(eventType, l);
        }
        return this;
    }