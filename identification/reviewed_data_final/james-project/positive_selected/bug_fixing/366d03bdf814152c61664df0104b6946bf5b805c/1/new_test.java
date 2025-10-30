    public void buildShouldWork() {
        Mailbox expectedMailbox = new Mailbox("id", "name", Optional.of("parentId"), Optional.of(Role.DRAFTS), 123, 
                true, true, true, true, true, true, true, 456, 789, 741, 852);

        Mailbox mailbox = Mailbox.builder()
            .id("id")
            .name("name")
            .parentId("parentId")
            .role(Optional.of(Role.DRAFTS))
            .sortOrder(123)
            .mustBeOnlyMailbox(true)
            .mayReadItems(true)
            .mayAddItems(true)
            .mayRemoveItems(true)
            .mayCreateChild(true)
            .mayRename(true)
            .mayDelete(true)
            .totalMessages(456)
            .unreadMessages(789)
            .totalThreads(741)
            .unreadThreads(852)
            .build();

        assertThat(mailbox).isEqualToComparingFieldByField(expectedMailbox);
    }