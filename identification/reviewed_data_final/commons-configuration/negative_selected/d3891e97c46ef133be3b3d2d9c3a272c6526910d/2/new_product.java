    public Object clone()
    {
        beginRead();
        try
        {
            CombinedConfiguration copy = (CombinedConfiguration) super.clone();
            copy.initChildCollections();
            for (ConfigData cd : configurations)
            {
                copy.addConfiguration(ConfigurationUtils.cloneConfiguration(cd
                        .getConfiguration()), cd.getName(), cd.getAt());
            }

            copy.setRootNode(new DefaultConfigurationNode());
            return copy;
        }
        finally
        {
            endRead();
        }
    }