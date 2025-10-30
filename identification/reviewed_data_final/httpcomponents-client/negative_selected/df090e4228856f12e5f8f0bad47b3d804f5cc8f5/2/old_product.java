    HeaderGroup mergeHeaders(final HttpCacheEntry entry, final HttpResponse response) {
        final HeaderGroup headerGroup = new HeaderGroup();
        for (final Iterator<Header> it = entry.headerIterator(); it.hasNext(); ) {
            final Header entryHeader = it.next();
            final String headerName = entryHeader.getName();
            if (!response.containsHeader(headerName)) {
                headerGroup.addHeader(entryHeader);
            }
        }
        final Set<String> responseHopByHop = HttpCacheEntryFactory.hopByHopConnectionSpecific(response);
        for (final Iterator<Header> it = response.headerIterator(); it.hasNext(); ) {
            final Header responseHeader = it.next();
            final String headerName = responseHeader.getName();
            if (!responseHopByHop.contains(headerName.toLowerCase(Locale.ROOT))) {
                headerGroup.addHeader(responseHeader);
            }
        }
        return headerGroup;
    }