    public static FileLocator fullyInitializedLocator(FileLocator locator)
    {
        if (!isLocationDefined(locator))
        {
            return null;
        }

        if (locator.getBasePath() != null && locator.getFileName() != null
                && locator.getSourceURL() != null)
        {
            // already fully initialized
            return locator;
        }

        if (locator.getSourceURL() != null)
        {
            return fullyInitializedLocatorFromURL(locator);
        }
        return fullyInitializedLocatorFromPathAndName(locator);
    }