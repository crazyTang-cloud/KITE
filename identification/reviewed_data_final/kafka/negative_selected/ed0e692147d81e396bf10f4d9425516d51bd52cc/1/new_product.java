    long segmentId(final long timestamp) {
        return timestamp / segmentInterval;
    }