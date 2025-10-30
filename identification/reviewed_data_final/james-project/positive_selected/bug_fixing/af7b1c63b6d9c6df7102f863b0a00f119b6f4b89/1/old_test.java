    public void buildShouldWorkWhenGivenInMailboxes() {
        FilterCondition filterCondition = FilterCondition.builder()
                .inMailboxes(ImmutableList.of("1", "2"))
                .build();
        assertThat(filterCondition.getInMailboxes()).containsOnly("1", "2");
    }