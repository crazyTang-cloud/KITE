    public void getMailboxNameFromIdShouldReturnEmptyWhenMailboxDoesntExist() throws Exception {
        Optional<String> optionalName = sut.getMailboxNameFromId(InMemoryId.of(987), mailboxSession);
        assertThat(optionalName).isEmpty();
    }