    public Publisher<BlobId> backupAccount(User user) throws IOException, MailboxException {
        MailboxSession session = mailboxManager.createSystemSession(user.asString());
        List<MailAccountContent> mailboxesWithMessages = getAllMailboxesForUser(session);
        List<MailboxWithAnnotations> mailboxes = mailboxesWithMessages.stream().map(m -> m.mailboxWithAnnotations).collect(Collectors.toList());
        Stream<MessageResult> messages = allMessagesForUser(mailboxesWithMessages);
        return saveToStore(mailboxes, messages);
    }