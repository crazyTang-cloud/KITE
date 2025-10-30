    public BigDecimal[] getBigDecimalArray(String key, BigDecimal[] defaultValue)
    {
        return get(BigDecimal[].class, key, defaultValue);
    }