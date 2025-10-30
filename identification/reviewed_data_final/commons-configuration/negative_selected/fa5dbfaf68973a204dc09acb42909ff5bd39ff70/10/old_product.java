    public byte[] getByteArray(String key, byte[] defaultValue)
    {
        return get(byte[].class, key, defaultValue);
    }