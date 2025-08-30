    public List<Long> getExpendedDelays() {
        ImmutableList.Builder<Long> builder = ImmutableList.builder();
        for (Delay delay: delays) {
            builder.addAll(delay.getExpendendDelays());
        }
        return builder.build();
    }