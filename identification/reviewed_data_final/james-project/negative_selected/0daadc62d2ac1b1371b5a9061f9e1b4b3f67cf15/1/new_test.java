    public void retrieveAllMailboxesShouldBeEmptyByDefault() {
        List<SimpleMailbox> mailboxes = testee.retrieveAllMailboxes()
            .join()
            .collect(Guavate.toImmutableList());

        assertThat(mailboxes).isEmpty();
    }