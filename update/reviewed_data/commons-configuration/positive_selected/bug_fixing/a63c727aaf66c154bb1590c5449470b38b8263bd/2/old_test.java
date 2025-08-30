    public void testAddConfigurationListener() throws ConfigurationException
    {
        ConfigurationListener l1 =
                EasyMock.createMock(ConfigurationListener.class);
        ConfigurationListener l2 =
                EasyMock.createMock(ConfigurationListener.class);
        EasyMock.replay(l1, l2);
        BasicConfigurationBuilder<PropertiesConfiguration> builder =
                new BasicConfigurationBuilder<PropertiesConfiguration>(
                        PropertiesConfiguration.class)
                        .addConfigurationListener(l1);
        PropertiesConfiguration config = builder.getConfiguration();
        builder.addConfigurationListener(l2);
        assertTrue("Listeners not registered", config
                .getConfigurationListeners().containsAll(Arrays.asList(l1, l2)));
    }