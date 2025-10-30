    public synchronized void resetParameters()
    {
        for (FileBasedConfigurationBuilder<T> b : getManagedBuilders().values())
        {
            b.removeBuilderListener(managedBuilderDelegationListener);
        }
        getManagedBuilders().clear();
        super.resetParameters();
    }