    public Set<Long> segmentIds() {
        HashSet<Long> segmentIds = new HashSet<>();

        for (Segment segment : segments.values()) {
            if (segment != null)
                segmentIds.add(segment.id);
        }

        return segmentIds;
    }