    public void grantShouldStoreATokenOnUsername() throws Exception {
        AccessToken token = accessTokenManager.grantAccessToken("username");
        assertThat(accessTokenRepository.getUsernameFromToken(token)).isEqualTo("username");
    }