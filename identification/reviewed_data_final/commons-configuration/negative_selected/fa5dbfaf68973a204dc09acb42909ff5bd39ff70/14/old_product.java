    public BigInteger[] getBigIntegerArray(String key, BigInteger[] defaultValue)
    {
        return get(BigInteger[].class, key, defaultValue);
    }