    public static URL locate(final FileLocator locator) {
        if (locator == null) {
            return null;
        }

        return obtainLocationStrategy(locator).locate(obtainFileSystem(locator), locator);
    }