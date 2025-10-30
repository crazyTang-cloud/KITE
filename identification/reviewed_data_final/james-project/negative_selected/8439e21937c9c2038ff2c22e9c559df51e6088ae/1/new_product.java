    public MailboxSession createMailboxSession(HttpServletRequest httpRequest) {

        return getAccessToken(httpRequest)
            .filter(tokenManager::isValid)
            .map(AttachmentAccessToken::getUsername)
            .map(Username::of)
            .map(mailboxManager::createSystemSession)
            .orElseThrow(UnauthorizedException::new);
    }