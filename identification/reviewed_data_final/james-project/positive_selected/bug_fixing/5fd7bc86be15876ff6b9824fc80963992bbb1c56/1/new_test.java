    public void shouldAllowEmptyPropertyList() {
        GetMessagesRequest result = GetMessagesRequest.builder().accountId("accountId").ids().properties(new MessageProperty[0]).build();
        assertThat(result).isNotNull();
        assertThat(result.getProperties()).contains(ImmutableSet.of());
    }