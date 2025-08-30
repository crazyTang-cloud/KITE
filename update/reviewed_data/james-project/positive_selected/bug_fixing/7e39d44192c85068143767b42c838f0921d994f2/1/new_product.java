    public String getUsernameFromToken(AccessToken token) throws InvalidAccessToken {
        try {
            return accessTokenRepository.getUsernameFromToken(token).join().get();
        } catch (InvalidAccessToken invalidAccessToken) {
            throw invalidAccessToken;
        } catch (Throwable throwable) {
            throw Throwables.propagate(throwable);
        }
    }