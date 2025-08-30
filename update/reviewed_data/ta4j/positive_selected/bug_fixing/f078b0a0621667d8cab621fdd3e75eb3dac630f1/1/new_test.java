    public void add() {
        final var series = new BaseBarSeriesBuilder().withBarBuilderFactory(new TickBarBuilderFactory(5)).build();
        final var now = Instant.now();
        series.barBuilder().timePeriod(Duration.ofDays(1)).endTime(now).closePrice(1).volume(1).add();
        series.barBuilder()
                .timePeriod(Duration.ofDays(1))
                .endTime(now.plus(Duration.ofDays(1)))
                .closePrice(2)
                .volume(1)
                .add();
        series.barBuilder()
                .timePeriod(Duration.ofDays(1))
                .endTime(now.plus(Duration.ofDays(2)))
                .closePrice(5)
                .volume(1)
                .add();
        series.barBuilder()
                .timePeriod(Duration.ofDays(1))
                .endTime(now.plus(Duration.ofDays(3)))
                .closePrice(1)
                .volume(1)
                .add();
        series.barBuilder()
                .timePeriod(Duration.ofDays(1))
                .endTime(now.plus(Duration.ofDays(4)))
                .closePrice(4)
                .volume(2)
                .add();

        assertEquals(1, series.getBarCount());
        final var bar = series.getBar(0);
        assertNumEquals(6, bar.getVolume());
        assertNumEquals(1, bar.getOpenPrice());
        assertNumEquals(4, bar.getClosePrice());
        assertNumEquals(5, bar.getHighPrice());
        assertNumEquals(1, bar.getLowPrice());

        series.barBuilder()
                .timePeriod(Duration.ofDays(1))
                .endTime(now.plus(Duration.ofDays(5)))
                .closePrice(2)
                .volume(1)
                .add();
        series.barBuilder()
                .timePeriod(Duration.ofDays(1))
                .endTime(now.plus(Duration.ofDays(6)))
                .closePrice(3)
                .volume(1)
                .add();
        series.barBuilder()
                .timePeriod(Duration.ofDays(1))
                .endTime(now.plus(Duration.ofDays(7)))
                .closePrice(6)
                .volume(2)
                .add();
        series.barBuilder()
                .timePeriod(Duration.ofDays(1))
                .endTime(now.plus(Duration.ofDays(8)))
                .closePrice(2)
                .volume(1)
                .add();
        series.barBuilder()
                .timePeriod(Duration.ofDays(1))
                .endTime(now.plus(Duration.ofDays(9)))
                .closePrice(5)
                .volume(2)
                .add();
        assertEquals(2, series.getBarCount());

        final var bar2 = series.getBar(1);
        assertNumEquals(7, bar2.getVolume());
        assertNumEquals(2, bar2.getOpenPrice());
        assertNumEquals(5, bar2.getClosePrice());
        assertNumEquals(6, bar2.getHighPrice());
        assertNumEquals(2, bar2.getLowPrice());
    }