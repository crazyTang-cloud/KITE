    public List<Long> getExpandedDelays() {
        ImmutableList.Builder<Long> builder = ImmutableList.builder();
        for (Delay delay: delays) {
            builder.addAll(delay.getExpendendDelays());
        }
        return builder.build();
    }