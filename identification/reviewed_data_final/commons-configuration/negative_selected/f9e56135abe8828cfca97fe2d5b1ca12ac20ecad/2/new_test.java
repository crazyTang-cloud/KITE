    public void testRemoveErrorListener() throws ConfigurationException
    {
        ConfigurationErrorListener l1 =
                EasyMock.createMock(ConfigurationErrorListener.class);
        ConfigurationErrorListener l2 =
                EasyMock.createMock(ConfigurationErrorListener.class);
        EasyMock.replay(l1, l2);
        BasicConfigurationBuilder<PropertiesConfiguration> builder =
                new BasicConfigurationBuilder<PropertiesConfiguration>(
                        PropertiesConfiguration.class).addErrorListener(l1)
                        .addErrorListener(l2);
        builder.removeErrorListener(l2);
        PropertiesConfiguration config = builder.getConfiguration();
        assertFalse("Removed listener was registered", config
                .getErrorListeners().contains(l2));
        assertTrue("Listener not registered", config
                .getErrorListeners().contains(l1));
        builder.removeErrorListener(l1);
        assertFalse("Listener still registered", config
                .getErrorListeners().contains(l1));
    }