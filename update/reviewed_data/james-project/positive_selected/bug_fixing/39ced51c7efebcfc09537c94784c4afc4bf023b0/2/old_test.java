    public void getHighestModSeqShouldCallModSeqProvider() throws Exception {
        messageUtils.getHighestModSeq(mailbox);
        verify(modSeqProvider).highestModSeq(eq(mailboxSession), eq(mailbox));
    }