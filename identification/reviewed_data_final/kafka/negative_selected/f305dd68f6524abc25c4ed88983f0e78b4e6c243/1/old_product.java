    public void flush(final String namespace) {
        numFlushes++;

        final NamedCache cache = getCache(namespace);
        if (cache == null) {
            return;
        }
        cache.flush();

        if (log.isTraceEnabled()) {
            log.trace("{} Cache stats on flush: #puts={}, #gets={}, #evicts={}, #flushes={}",
                logPrefix, puts(), gets(), evicts(), flushes());
        }
    }