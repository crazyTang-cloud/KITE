    public void createMailboxSessionShouldThrowWhenNoAccessTokenProvided() {
        when(request.getParameter("access_token"))
            .thenReturn(null);

        assertThatThrownBy(() -> testee.createMailboxSession(request))
            .isExactlyInstanceOf(UnauthorizedException.class);
    }