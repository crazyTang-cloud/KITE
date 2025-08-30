    public void getLastUidShouldCallUidProvider() throws Exception {
        messageUtils.getLastUid(mailbox);
        verify(uidProvider).lastUid(eq(mailbox));
    }