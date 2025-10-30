    public String trimLeft(final String key)
    {
        if (key == null)
        {
            return StringUtils.EMPTY;
        }
        String result = key;
        while (hasLeadingDelimiter(result))
        {
            result = result.substring(getSymbols()
                    .getPropertyDelimiter().length());
        }
        return result;
    }