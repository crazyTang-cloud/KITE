    public synchronized BasicConfigurationBuilder<T> addErrorListener(
            ConfigurationErrorListener l)
    {
        super.addErrorListener(l);
        for (FileBasedConfigurationBuilder<T> b : getManagedBuilders().values())
        {
            b.addErrorListener(l);
        }
        return this;
    }