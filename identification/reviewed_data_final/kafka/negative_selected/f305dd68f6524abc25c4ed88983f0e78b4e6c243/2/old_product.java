    public void close(boolean clean,
                      final boolean isZombie) {
        log.debug("{} Closing", logPrefix);

        RuntimeException firstException = null;
        try {
            suspend(clean);
        } catch (final RuntimeException e) {
            clean = false;
            firstException = e;
            log.error("{} Could not close task due to the following error:", logPrefix, e);
        }

        closeSuspended(clean, isZombie, firstException);
    }