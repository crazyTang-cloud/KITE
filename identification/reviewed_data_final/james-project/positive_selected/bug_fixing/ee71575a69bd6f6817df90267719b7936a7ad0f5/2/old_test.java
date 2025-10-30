    public void retrieveMessageShouldReturnEmptyWhenMailNotFound() throws Exception {
        when(mailRepositoryStore.get(FIRST_REPOSITORY)).thenReturn(Optional.of(repository));

        assertThat(testee.retrieveMessage(FIRST_REPOSITORY, NAME_1))
            .isEmpty();
    }