    void addUnreadShouldBeIdempotent() {
        testee.addUnread(MAILBOX_ID, UID_1).join();

        testee.addUnread(MAILBOX_ID, UID_1).join();

        assertThat(testee.retrieveFirstUnread(MAILBOX_ID).join())
            .contains(UID_1);
    }