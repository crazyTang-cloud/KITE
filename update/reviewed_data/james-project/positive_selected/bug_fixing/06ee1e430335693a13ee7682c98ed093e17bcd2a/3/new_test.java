    void retrieveFirstUnreadShouldReturnLowestUnreadUid() {
        testee.addUnread(MAILBOX_ID, UID_1).block();

        testee.addUnread(MAILBOX_ID, UID_2).block();

        assertThat(testee.retrieveFirstUnread(MAILBOX_ID).block())
            .isEqualByComparingTo(UID_1);
    }