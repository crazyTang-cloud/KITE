    public void createMailboxSessionShouldThrowWhenNoAccessTokenProvided() {
        when(mockedRequest.param("access_token"))
            .thenReturn(null);

        assertThatThrownBy(() -> testee.createMailboxSession(mockedRequest).block())
            .isExactlyInstanceOf(UnauthorizedException.class);
    }