    public boolean checkAuthorizationHeader(HttpServletRequest httpRequest) {
        return extractTokensFromAuthHeaders(authenticationExtractor.authHeaders(httpRequest))
                .anyMatch(tokenManager::verify);
    }