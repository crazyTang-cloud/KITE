    public void createMailboxSessionShouldThrowWhenNoAccessTokenProvided() {
        when(mockedRequest.param("access_token"))
            .thenReturn(null);

        assertThat(testee.createMailboxSession(mockedRequest).blockOptional())
            .isEmpty();
    }