    public void testAddErrorListener() throws ConfigurationException
    {
        ConfigurationErrorListener l1 =
                EasyMock.createMock(ConfigurationErrorListener.class);
        ConfigurationErrorListener l2 =
                EasyMock.createMock(ConfigurationErrorListener.class);
        EasyMock.replay(l1, l2);
        BasicConfigurationBuilder<PropertiesConfiguration> builder =
                new BasicConfigurationBuilder<PropertiesConfiguration>(
                        PropertiesConfiguration.class).addErrorListener(l1);
        PropertiesConfiguration config = builder.getConfiguration();
        builder.addErrorListener(l2);
        assertTrue("Listeners not registered", config.getErrorListeners()
                .containsAll(Arrays.asList(l1, l2)));
    }