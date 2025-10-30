    public void addConfiguration(Configuration config, String name,
            String at)
    {
        beginWrite();
        try
        {
            ConfigData cd = new ConfigData(config, name, at);
            configurations.add(cd);
            if (name != null)
            {
                namedConfigurations.put(name, config);
            }
        }
        finally
        {
            endWrite();
        }
    }