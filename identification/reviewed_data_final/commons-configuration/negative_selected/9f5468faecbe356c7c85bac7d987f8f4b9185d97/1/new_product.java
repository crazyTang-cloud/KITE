    public void removeConfiguration(Configuration config)
    {
        beginWrite();
        try
        {
            // Make sure that you can't remove the inMemoryConfiguration from
            // the CompositeConfiguration object
            if (!config.equals(inMemoryConfiguration))
            {
                configList.remove(config);
            }
        }
        finally
        {
            endWrite();
        }
    }