    public void retrieveMessageShouldReturnEmptyWhenMailNotFound() throws Exception {
        when(mailRepositoryStore.getByPath(FIRST_REPOSITORY_PATH)).thenReturn(Stream.of(repository));

        assertThat(testee.retrieveMessage(FIRST_REPOSITORY_PATH, NAME_1))
            .isEmpty();
    }