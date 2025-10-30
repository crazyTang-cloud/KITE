    public synchronized BasicConfigurationBuilder<T> addErrorListener(
            ConfigurationErrorListener l)
    {
        super.addErrorListener(l);
        for (FileBasedConfigurationBuilder<T> b : managedBuilders.values())
        {
            b.addErrorListener(l);
        }
        return this;
    }