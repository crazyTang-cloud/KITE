    public Object escapeList(final List<?> values, final ValueTransformer transformer)
    {
        final Object[] escapedValues = new String[values.size()];
        int idx = 0;
        for (final Object v : values)
        {
            escapedValues[idx++] = escape(v, transformer);
        }
        return StringUtils.join(escapedValues, getDelimiter());
    }