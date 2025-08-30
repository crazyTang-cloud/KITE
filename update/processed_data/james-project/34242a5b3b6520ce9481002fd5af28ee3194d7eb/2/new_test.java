    public void givenASingleNumberToRangeShouldReturnOneRange() {
        List<MessageRange> ranges = MessageRange.toRanges(Arrays.asList(MessageUid.of(1L)));
        assertThat(ranges).containsExactly(MessageUid.of(1).toRange());
    }