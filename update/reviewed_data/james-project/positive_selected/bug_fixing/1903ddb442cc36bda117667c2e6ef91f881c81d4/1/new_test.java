    void findMailboxByPathShouldReturnMailboxWhenExistsInV1Table() {
        mailboxDAO.save(MAILBOX)
            .block();
        mailboxPathDAO.save(MAILBOX_PATH, MAILBOX_ID)
            .block();

        Mailbox mailbox = testee.findMailboxByPath(MAILBOX_PATH).block();

        assertThat(mailbox.generateAssociatedPath()).isEqualTo(MAILBOX_PATH);
    }