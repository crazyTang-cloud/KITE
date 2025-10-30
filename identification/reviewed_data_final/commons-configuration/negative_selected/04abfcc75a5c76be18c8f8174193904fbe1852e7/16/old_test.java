    public void testSetPath() throws MalformedURLException
    {
        final FileHandler handler = new FileHandler();
        handler.setPath(ConfigurationAssert.TEST_DIR_NAME + File.separator
                + TEST_FILENAME);
        assertEquals("Wrong file name", TEST_FILENAME, handler.getFileName());
        assertEquals("Wrong base path",
                ConfigurationAssert.TEST_DIR.getAbsolutePath(),
                handler.getBasePath());
        final File file = ConfigurationAssert.getTestFile(TEST_FILENAME);
        assertEquals("Wrong path", file.getAbsolutePath(), handler.getPath());
        assertEquals("Wrong URL", file.toURI().toURL(), handler.getURL());
        assertNull("Got a URL", handler.getFileLocator().getSourceURL());
    }