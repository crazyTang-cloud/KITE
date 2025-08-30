    public void checkAuthorizationHeaderShouldReturnFalseWhenAuthHeadersAreInvalid() {
        String wrongAuthHeader = "invalid";
        String invalidAuthHeader = "INVALID";

        when(stubTokenVerifier.verify(wrongAuthHeader)).thenReturn(false);
        when(stubTokenVerifier.verify(invalidAuthHeader)).thenReturn(false);

        Stream<String> authHeadersStream = Stream.of(wrongAuthHeader, invalidAuthHeader)
                .map(h -> JWTAuthenticationStrategy.AUTHORIZATION_HEADER_PREFIX + h);
        assertThat(testee.checkAuthorizationHeader(authHeadersStream)).isFalse();
    }