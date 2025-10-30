    public boolean deregisterLookup(String prefix)
    {
        return localLookups.remove(prefix) != null;
    }