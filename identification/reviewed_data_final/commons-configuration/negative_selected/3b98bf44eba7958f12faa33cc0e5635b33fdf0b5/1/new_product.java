    public boolean deregisterLookup(String prefix)
    {
        return prefixLookups.remove(prefix) != null;
    }