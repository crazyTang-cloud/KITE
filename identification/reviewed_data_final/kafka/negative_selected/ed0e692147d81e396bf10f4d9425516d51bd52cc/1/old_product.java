    long segmentId(long timestamp) {
        return timestamp / segmentInterval;
    }