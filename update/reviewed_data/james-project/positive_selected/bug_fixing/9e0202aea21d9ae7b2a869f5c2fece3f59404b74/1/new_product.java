    public void archive(List<Mailbox> mailboxes, Stream<MailboxMessage> messages, OutputStream destination) throws IOException {
        try (ZipArchiveOutputStream archiveOutputStream = new ZipArchiveOutputStream(destination)) {
            for (Mailbox mailbox: mailboxes) {
                storeInArchive(mailbox, archiveOutputStream);
            }
            messages.forEach(Throwing.<MailboxMessage>consumer(message -> {
                storeInArchive(message, archiveOutputStream);
            }).sneakyThrow());
            archiveOutputStream.finish();
        }
    }