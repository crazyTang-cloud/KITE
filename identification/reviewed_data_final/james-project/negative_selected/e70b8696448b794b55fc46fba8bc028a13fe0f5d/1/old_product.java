    void assertUserCanSendFrom(Username connectedUser, Optional<Username> fromUser) throws MailboxSendingNotAllowedException {
        if (!fromUser.filter(from -> canSendFrom.userCanSendFrom(connectedUser, from))
            .isPresent()) {
            String allowedSender = connectedUser.asString();
            throw new MailboxSendingNotAllowedException(allowedSender);
        }
    }