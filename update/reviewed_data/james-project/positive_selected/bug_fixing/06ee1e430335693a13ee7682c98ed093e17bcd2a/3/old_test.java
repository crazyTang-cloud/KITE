    void retrieveFirstUnreadShouldReturnLowestUnreadUid() {
        testee.addUnread(MAILBOX_ID, UID_1).join();

        testee.addUnread(MAILBOX_ID, UID_2).join();

        assertThat(testee.retrieveFirstUnread(MAILBOX_ID).join())
            .contains(UID_1);
    }