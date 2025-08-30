    public void builderShouldWork() {
        MailboxCreationId creationId = MailboxCreationId.of("creationId");
        MailboxRequest mailboxRequest = MailboxRequest.builder()
            .name("mailboxRequest")
            .build();
        ImmutableList<String> destroy = ImmutableList.of("destroyId");
        SetMailboxesRequest expected = new SetMailboxesRequest(ImmutableMap.of(creationId, mailboxRequest), destroy);
        
        SetMailboxesRequest actual = SetMailboxesRequest.builder()
            .create(creationId, mailboxRequest)
            .destroy(destroy)
            .build();
        
        assertThat(actual).isEqualToComparingFieldByField(expected);
    }