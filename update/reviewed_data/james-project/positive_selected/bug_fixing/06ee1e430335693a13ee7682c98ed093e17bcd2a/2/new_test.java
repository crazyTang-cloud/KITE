    void removeUnreadShouldReturnWhenNoData() {
        testee.removeUnread(MAILBOX_ID, UID_1).block();

        assertThat(testee.retrieveFirstUnread(MAILBOX_ID).hasElement().block())
            .isFalse();
    }