    String segmentName(final long segmentId) {
        // previous format used - as a separator so if this changes in the future
        // then we should use something different.
        return name + ":" + segmentId * segmentInterval;
    }