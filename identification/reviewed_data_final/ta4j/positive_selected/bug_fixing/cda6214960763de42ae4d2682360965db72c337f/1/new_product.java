    public Period getPeriod() {
        return new Period(Math.min(ticks.get(1).getEndTime().getMillis() - ticks.get(0).getEndTime().getMillis(), ticks
                .get(2).getEndTime().getMillis()
                - ticks.get(1).getEndTime().getMillis()));
    }