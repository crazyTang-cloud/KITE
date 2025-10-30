    protected Date getExpirationDate(final HttpCacheEntry entry) {
        final Header expiresHeader = entry.getFirstHeader(HeaderConstants.EXPIRES);
        if (expiresHeader == null) {
            return null;
        }
        try {
            return DateUtils.parseDate(expiresHeader.getValue());
        } catch (final DateParseException dpe) {
            // malformed expires header
        }
        return null;
    }