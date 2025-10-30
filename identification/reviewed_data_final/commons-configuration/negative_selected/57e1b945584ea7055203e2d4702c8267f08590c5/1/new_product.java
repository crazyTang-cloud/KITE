    public static URL locate(final FileLocator locator) {
        if (locator == null) {
            return null;
        }

        return getLocationStrategy(locator).locate(getFileSystem(locator), locator);
    }