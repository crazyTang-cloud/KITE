    public void getBarDataTest() {
        // Default series
        assertEquals(bars, defaultSeries.getBarData());
        // Constrained series
        assertNotEquals(bars, subSeries.getBarData());
        // Empty series
        assertEquals(0, emptySeries.getBarData().size());
    }