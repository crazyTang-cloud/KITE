    public void testSetBasePathFileScheme()
    {
        final FileHandler handler = new FileHandler();
        handler.setBasePath("file:/test/path/");
        assertEquals("Wrong base path", "file:///test/path/", handler
                .getFileLocator().getBasePath());
    }