    public void getParentIdFromMailboxPathShouldReturNullWhenRootMailbox() throws Exception {
        MailboxPath mailboxPath = new MailboxPath("#private", user, "mailbox");
        mailboxManager.createMailbox(mailboxPath, mailboxSession);

        String id = sut.getParentIdFromMailboxPath(mailboxPath, mailboxSession);
        assertThat(id).isNull();
    }