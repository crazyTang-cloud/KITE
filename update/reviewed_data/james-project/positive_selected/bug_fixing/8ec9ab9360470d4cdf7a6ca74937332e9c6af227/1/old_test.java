    public void getMailboxNameFromIdShouldReturnEmptyWhenMailboxDoesntExist() throws Exception {
        Optional<String> optionalName = sut.getMailboxNameFromId("unknown", mailboxSession);
        assertThat(optionalName).isEmpty();
    }