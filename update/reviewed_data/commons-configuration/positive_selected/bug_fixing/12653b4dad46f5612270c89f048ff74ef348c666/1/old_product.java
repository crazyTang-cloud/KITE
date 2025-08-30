    public synchronized BasicConfigurationBuilder<T> addConfigurationListener(
            ConfigurationListener l)
    {
        super.addConfigurationListener(l);
        for (FileBasedConfigurationBuilder<T> b : getManagedBuilders().values())
        {
            b.addConfigurationListener(l);
        }
        return this;
    }