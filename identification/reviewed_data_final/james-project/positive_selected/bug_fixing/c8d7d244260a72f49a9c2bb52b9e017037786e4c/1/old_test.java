    void retrieveMailboxCounterShouldWorkWhenFullRow() throws Exception {
        testee.incrementCount(MAILBOX_ID).block();
        testee.incrementUnseen(MAILBOX_ID).block();

        assertThat(testee.retrieveMailboxCounters(mailbox).block())
            .isEqualTo(MailboxCounters.builder()
                .count(1L)
                .unseen(1L)
                .build());
    }