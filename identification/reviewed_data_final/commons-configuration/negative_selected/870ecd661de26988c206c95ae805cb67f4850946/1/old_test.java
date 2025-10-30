    public void testLocateSuccess() throws ConfigurationException
    {
        FileHandler handler = new FileHandler();
        handler.setFileName(TEST_FILENAME);
        assertTrue("Wrong result", handler.locate());
        FileLocator locator = handler.getFileLocator();
        assertNotNull("URL not filled", locator.getSourceURL());
        assertNotNull("Base path not filled", locator.getBasePath());
        assertEquals("Wrong file name", TEST_FILENAME, locator.getFileName());

        // check whether the correct URL was obtained
        PropertiesConfiguration config = new PropertiesConfiguration();
        FileHandler h2 = new FileHandler(config);
        h2.setURL(locator.getSourceURL());
        h2.load();
        assertTrue("Configuration not loaded",
                config.getBoolean("configuration.loaded"));
    }