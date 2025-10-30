    public List<BigDecimal> getBigDecimalList(final String key, final List<BigDecimal> defaultValue)
    {
        return getList(BigDecimal.class, key, defaultValue);
    }