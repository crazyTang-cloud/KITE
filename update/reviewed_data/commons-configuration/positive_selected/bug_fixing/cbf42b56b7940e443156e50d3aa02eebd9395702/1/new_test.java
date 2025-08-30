    public void testAddConfigurationListener() throws ConfigurationException
    {
        @SuppressWarnings("unchecked")
        EventListener<ConfigurationEvent> l1 =
                EasyMock.createMock(EventListener.class);
        @SuppressWarnings("unchecked")
        EventListener<Event> l2 =
                EasyMock.createMock(EventListener.class);
        EasyMock.replay(l1, l2);
        MultiFileConfigurationBuilder<XMLConfiguration> builder =
                createTestBuilder(null);
        builder.addConfigurationListener(ConfigurationEvent.ANY, l1);
        switchToConfig(1);
        XMLConfiguration config = builder.getConfiguration();
        assertTrue("Listener not added", config.getEventListeners(ConfigurationEvent.ANY)
                .contains(l1));
        builder.addConfigurationListener(Event.ANY, l2);
        assertTrue("Listener 2 not added", config.getEventListeners(Event.ANY)
                .contains(l2));
        assertTrue("Wrong result", builder.removeConfigurationListener(Event.ANY, l2));
        assertFalse("Wrong result after removal",
                builder.removeConfigurationListener(Event.ANY, l2));
        assertFalse("Listener not removed", config.getEventListeners(Event.ANY)
                .contains(l2));
        switchToConfig(2);
        XMLConfiguration config2 = builder.getConfiguration();
        assertFalse("Listener not globally removed", config2
                .getEventListeners(Event.ANY).contains(l2));
    }