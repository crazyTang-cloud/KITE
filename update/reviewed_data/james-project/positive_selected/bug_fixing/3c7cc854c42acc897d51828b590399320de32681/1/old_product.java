    public MailboxSession createMailboxSession(Stream<String> authHeaders) throws MailboxSessionCreationException, NoValidAuthHeaderException {

        Stream<String> userLoginStream = extractTokensFromAuthHeaders(authHeaders)
                .filter(tokenManager::verify)
                .map(tokenManager::extractLogin);

        Stream<MailboxSession> mailboxSessionStream = userLoginStream
                .map(l -> {
                    try {
                        return mailboxManager.createSystemSession(l, LOG);
                    } catch (MailboxException e) {
                        throw new MailboxSessionCreationException(e);
                    }
                });

        return mailboxSessionStream
                .findFirst()
                .orElseThrow(() -> new NoValidAuthHeaderException());
    }