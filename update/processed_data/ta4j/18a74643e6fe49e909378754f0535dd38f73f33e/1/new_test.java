    public void applyFor() {
        final DateTimeFormatter dtf = DateTimeFormat.forPattern("yyyy-MM-dd");
        series = new MockTimeSeries(
                new double[] { 1d, 2d, 3d, 4d, 5d, 5d, 5d, 5d, 5d, 5d },
                new DateTime[] {
                    dtf.parseDateTime("2013-12-27"),
                    dtf.parseDateTime("2013-12-28"),
                    dtf.parseDateTime("2013-12-29"),
                    dtf.parseDateTime("2013-12-30"),
                    dtf.parseDateTime("2013-12-31"),
                    dtf.parseDateTime("2014-01-04"),
                    dtf.parseDateTime("2014-01-05"),
                    dtf.parseDateTime("2014-01-06"),
                    dtf.parseDateTime("2014-01-07"),
                    dtf.parseDateTime("2014-01-08")
                });
        TimeSeriesSlicer slicer = new RegularSlicer(series, new Period().withWeeks(1));

        Operation[] buy = new Operation[] { new Operation(0, OperationType.BUY), null, null, null, null, null, null, null, null,null };
        Operation[] sell = new Operation[] { null, null, null, null, new Operation(4, OperationType.SELL), null, null, null, null,null };
        Strategy fakeStrategy = new MockStrategy(buy, sell);
        Decision decision = new Decision(fakeStrategy, slicer.getSlice(0), criterion);
        Decision nextDecision = new Decision(fakeStrategy, slicer.getSlice(1), criterion);

        Decision appliedDecision = decision.applyFor(slicer.getSlice(1));

        assertThat(appliedDecision).isEqualTo(nextDecision);
        assertThat(appliedDecision.evaluateCriterion()).isEqualTo(1d);
    }