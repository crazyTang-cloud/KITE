    public byte[] getByteArray(final String key, final byte[] defaultValue)
    {
        return get(byte[].class, key, defaultValue);
    }