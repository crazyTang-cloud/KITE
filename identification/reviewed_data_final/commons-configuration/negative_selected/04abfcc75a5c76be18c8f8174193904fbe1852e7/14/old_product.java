    public String attributeName(final String key)
    {
        return isAttributeKey(key) ? removeAttributeMarkers(key) : key;
    }