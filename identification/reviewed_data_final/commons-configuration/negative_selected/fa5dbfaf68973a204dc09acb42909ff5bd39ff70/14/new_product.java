    public BigInteger[] getBigIntegerArray(final String key, final BigInteger[] defaultValue)
    {
        return get(BigInteger[].class, key, defaultValue);
    }