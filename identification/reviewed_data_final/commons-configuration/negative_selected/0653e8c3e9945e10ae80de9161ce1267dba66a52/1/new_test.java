    public void testFullyInitializedLocatorUndefined()
    {
        assertNull("Got a result",
                FileLocatorUtils.fullyInitializedLocator(FileLocatorUtils
                        .fileLocator().create()));
    }