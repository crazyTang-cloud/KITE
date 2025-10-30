    public void testRemoveConfigurationListener() throws ConfigurationException
    {
        ConfigurationListener l1 =
                EasyMock.createMock(ConfigurationListener.class);
        ConfigurationListener l2 =
                EasyMock.createMock(ConfigurationListener.class);
        EasyMock.replay(l1, l2);
        BasicConfigurationBuilder<PropertiesConfiguration> builder =
                new BasicConfigurationBuilder<PropertiesConfiguration>(
                        PropertiesConfiguration.class)
                        .addConfigurationListener(l1).addConfigurationListener(
                                l2);
        builder.removeConfigurationListener(l2);
        PropertiesConfiguration config = builder.getConfiguration();
        assertFalse("Removed listener was registered", config
                .getConfigurationListeners().contains(l2));
        assertTrue("Listener not registered", config
                .getConfigurationListeners().contains(l1));
        builder.removeConfigurationListener(l1);
        assertFalse("Listener still registered", config
                .getConfigurationListeners().contains(l1));
    }