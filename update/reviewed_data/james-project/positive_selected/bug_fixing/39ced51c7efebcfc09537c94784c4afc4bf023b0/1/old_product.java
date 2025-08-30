    public ModSeq nextModSeq(Mailbox mailbox) throws MailboxException {
        return modSeqProvider.nextModSeq(mailboxSession, mailbox);
    }