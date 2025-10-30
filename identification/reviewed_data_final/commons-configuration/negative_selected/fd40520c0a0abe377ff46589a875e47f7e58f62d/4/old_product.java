    public synchronized void resetParameters()
    {
        for (FileBasedConfigurationBuilder<T> b : managedBuilders.values())
        {
            b.removeBuilderListener(managedBuilderDelegationListener);
        }
        managedBuilders.clear();
        super.resetParameters();
    }