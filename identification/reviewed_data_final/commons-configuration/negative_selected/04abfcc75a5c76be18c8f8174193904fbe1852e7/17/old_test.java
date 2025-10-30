    public void testGetFileSystemDefault()
    {
        final FileHandler handler = new FileHandler(new FileBasedTestImpl());
        assertEquals("Wrong default file system",
                FileLocatorUtils.DEFAULT_FILE_SYSTEM, handler.getFileSystem());
    }