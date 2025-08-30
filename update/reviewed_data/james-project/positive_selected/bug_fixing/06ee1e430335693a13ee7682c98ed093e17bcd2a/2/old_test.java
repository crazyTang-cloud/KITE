    void removeUnreadShouldReturnWhenNoData() {
        testee.removeUnread(MAILBOX_ID, UID_1).join();

        assertThat(testee.retrieveFirstUnread(MAILBOX_ID).join())
            .isEmpty();
    }