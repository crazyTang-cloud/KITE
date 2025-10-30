    public void testAddConfigurationListener() throws ConfigurationException
    {
        ConfigurationListener l1 =
                EasyMock.createMock(ConfigurationListener.class);
        ConfigurationListener l2 =
                EasyMock.createMock(ConfigurationListener.class);
        EasyMock.replay(l1, l2);
        MultiFileConfigurationBuilder<XMLConfiguration> builder =
                createTestBuilder(null);
        assertSame("Wrong result", builder,
                builder.addConfigurationListener(l1));
        switchToConfig(1);
        XMLConfiguration config = builder.getConfiguration();
        assertTrue("Listener not added", config.getConfigurationListeners()
                .contains(l1));
        builder.addConfigurationListener(l2);
        assertTrue("Listener 2 not added", config.getConfigurationListeners()
                .contains(l2));
        builder.removeConfigurationListener(l2);
        assertFalse("Listener not removed", config.getConfigurationListeners()
                .contains(l2));
        switchToConfig(2);
        XMLConfiguration config2 = builder.getConfiguration();
        assertFalse("Listener not globally removed", config2
                .getConfigurationListeners().contains(l2));
    }