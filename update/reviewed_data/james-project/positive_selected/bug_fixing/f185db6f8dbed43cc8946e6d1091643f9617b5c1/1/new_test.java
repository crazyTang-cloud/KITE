    public void builderShouldWork() throws MailboxException {
        //Given
        MailboxCreationId creationId = MailboxCreationId.of("creationId");
        String mailboxId = "mailboxId";
        MailboxCreateRequest mailboxRequest = MailboxCreateRequest.builder()
            .name("mailboxRequest")
            .build();
        ImmutableList<String> destroy = ImmutableList.of("destroyId");
        MailboxUpdateRequest mailboxUpdateRequest = MailboxUpdateRequest.builder()
            .name("mailboxUpdateRequest")
            .build();
        SetMailboxesRequest expected = new SetMailboxesRequest(ImmutableMap.of(creationId, mailboxRequest), ImmutableMap.of(mailboxId, mailboxUpdateRequest), destroy);

        //When
        SetMailboxesRequest actual = SetMailboxesRequest.builder()
            .create(creationId, mailboxRequest)
            .update(mailboxId, mailboxUpdateRequest)
            .destroy(destroy)
            .build();

        //Then
        assertThat(actual).isEqualToComparingFieldByField(expected);
    }