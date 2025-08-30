    public void givenASingleNumberToRangeShouldReturnOneRange() {
        List<MessageRange> ranges = MessageRange.toRanges(Arrays.asList(1L));
        assertThat(ranges).containsExactly(MessageRange.one(1));
    }