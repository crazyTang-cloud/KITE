    public void shouldGetSegmentNameFromId() throws Exception {
        assertEquals("test.0", segments.segmentName(0));
        assertEquals("test." + segmentInterval, segments.segmentName(1));
        assertEquals("test." + 2 * segmentInterval, segments.segmentName(2));
    }