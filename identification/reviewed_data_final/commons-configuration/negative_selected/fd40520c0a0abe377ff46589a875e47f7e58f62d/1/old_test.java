    public void testAddErrorListener() throws ConfigurationException
    {
        ConfigurationErrorListener l1 =
                EasyMock.createMock(ConfigurationErrorListener.class);
        ConfigurationErrorListener l2 =
                EasyMock.createMock(ConfigurationErrorListener.class);
        EasyMock.replay(l1, l2);
        MultiFileConfigurationBuilder<XMLConfiguration> builder =
                createTestBuilder(null);
        assertSame("Wrong result", builder, builder.addErrorListener(l1));
        switchToConfig(1);
        XMLConfiguration config = builder.getConfiguration();
        assertTrue("Listener not added", config.getErrorListeners()
                .contains(l1));
        builder.addErrorListener(l2);
        assertTrue("Listener 2 not added",
                config.getErrorListeners().contains(l2));
        builder.removeErrorListener(l2);
        assertFalse("Listener not removed", config.getErrorListeners()
                .contains(l2));
        switchToConfig(2);
        XMLConfiguration config2 = builder.getConfiguration();
        assertFalse("Listener not globally removed", config2
                .getErrorListeners().contains(l2));
    }