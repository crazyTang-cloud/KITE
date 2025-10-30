    public long[] getLongArray(String key, long[] defaultValue)
    {
        return get(long[].class, key, defaultValue);
    }