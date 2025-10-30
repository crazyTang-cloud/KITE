    public void splitEvery3Ticks() {
        TimeSeries series = new MockTimeSeries(
                date.withYear(2010),
                date.withYear(2011),
                date.withYear(2012),
                date.withYear(2015),
                date.withYear(2016),
                date.withYear(2017),
                date.withYear(2018),
                date.withYear(2019));

        List<TimeSeries> subseries = series.split(3);

        assertEquals(3, subseries.size());

        assertEquals(0, subseries.get(0).getBegin());
        assertEquals(2, subseries.get(0).getEnd());

        assertEquals(3, subseries.get(1).getBegin());
        assertEquals(5, subseries.get(1).getEnd());

        assertEquals(6, subseries.get(2).getBegin());
        assertEquals(7, subseries.get(2).getEnd());
    }