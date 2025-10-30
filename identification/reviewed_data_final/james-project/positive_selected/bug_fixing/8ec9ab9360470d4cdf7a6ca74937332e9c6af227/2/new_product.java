    public Optional<Mailbox> mailboxFromMailboxId(MailboxId mailboxId, MailboxSession mailboxSession) {
        try {
            return getMailboxFromId(mailboxId, mailboxSession)
                .flatMap(jamesMailbox ->
                    mailboxFromMailboxPath(new MailboxPath(jamesMailbox.getNamespace(), mailboxSession.getUser().getUserName(), jamesMailbox.getName()), 
                            mailboxSession)
                );
        } catch (MailboxException e) {
            return Optional.empty();
        }
    }