    public void shouldAllowEmptyPropertyList() {
        GetMessagesRequest result = GetMessagesRequest.builder()
                .accountId("accountId")
                .ids()
                .properties(ImmutableList.of())
                .build();
        assertThat(result).isNotNull();
        assertThat(result.getProperties().getOptionalMessageProperties()).hasValue(ImmutableSet.of());
        assertThat(result.getProperties().getOptionalHeadersProperties()).hasValue(ImmutableSet.of());
    }