    public boolean checkAuthorizationHeader(Stream<String> authHeaders) {
        return extractTokensFromAuthHeaders(authHeaders)
                .anyMatch(tokenManager::verify);
    }