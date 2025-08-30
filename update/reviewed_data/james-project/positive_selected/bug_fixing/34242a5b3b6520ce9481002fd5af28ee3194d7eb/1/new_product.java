    public MessageUid nextUid(MailboxSession session, Mailbox mailbox) throws MailboxException {
        if (client.getState() == CuratorFrameworkState.STARTED) {
            DistributedAtomicLong uid = new DistributedAtomicLong(client, pathForMailbox(mailbox), retryPolicy);
            try {
                uid.increment();
                AtomicValue<Long> value = uid.get();
                if (value.succeeded()) {
                    return MessageUid.of(value.postValue());
                }
            } catch (Exception e) {
                throw new MailboxException("Exception incrementing UID for session " + session, e);
            }
        }
        throw new MailboxException("Curator client is closed.");
    }