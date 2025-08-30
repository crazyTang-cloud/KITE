    public Period getPeriod() {
        return new Period(Math.min(ticks.get(1).getDate().getMillis() - ticks.get(0).getDate().getMillis(), ticks
                .get(2).getDate().getMillis()
                - ticks.get(1).getDate().getMillis()));
    }