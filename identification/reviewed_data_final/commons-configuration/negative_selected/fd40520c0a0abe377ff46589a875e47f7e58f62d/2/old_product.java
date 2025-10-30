    public synchronized BasicConfigurationBuilder<T> addConfigurationListener(
            ConfigurationListener l)
    {
        super.addConfigurationListener(l);
        for (FileBasedConfigurationBuilder<T> b : managedBuilders.values())
        {
            b.addConfigurationListener(l);
        }
        return this;
    }