    public ImmutableList<Duration> getExpandedDelays() {
        ImmutableList.Builder<Duration> builder = ImmutableList.builder();
        for (Delay delay: delays) {
            builder.addAll(delay.getExpendendDelays());
        }
        return builder.build();
    }