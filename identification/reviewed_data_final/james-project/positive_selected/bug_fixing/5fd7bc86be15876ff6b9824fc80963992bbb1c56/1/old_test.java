    public void shouldAllowEmptyPropertyList() {
        GetMessagesRequest result = GetMessagesRequest.builder().accountId("accountId").ids().properties(new Property[0]).build();
        assertThat(result).isNotNull();
        assertThat(result.getProperties()).contains(ImmutableList.of());
    }