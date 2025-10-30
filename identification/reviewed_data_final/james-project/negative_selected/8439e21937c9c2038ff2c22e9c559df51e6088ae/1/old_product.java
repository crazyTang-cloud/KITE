    public MailboxSession createMailboxSession(HttpServletRequest httpRequest) throws MailboxSessionCreationException, NoValidAuthHeaderException {

        return getAccessToken(httpRequest)
            .filter(tokenManager::isValid)
            .map(AttachmentAccessToken::getUsername)
            .map(Username::of)
            .map(this::createSystemSession)
            .orElseThrow(UnauthorizedException::new);
    }