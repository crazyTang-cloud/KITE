    public BigDecimal[] getBigDecimalArray(final String key, final BigDecimal[] defaultValue)
    {
        return get(BigDecimal[].class, key, defaultValue);
    }