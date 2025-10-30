    public int[] getIntArray(String key, int[] defaultValue)
    {
        return get(int[].class, key, defaultValue);
    }