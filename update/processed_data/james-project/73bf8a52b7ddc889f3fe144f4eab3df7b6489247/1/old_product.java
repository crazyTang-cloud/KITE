    public void archive(List<MailboxMessage> messages, OutputStream destination) throws IOException {
        try (ZipArchiveOutputStream archiveOutputStream = new ZipArchiveOutputStream(destination)) {
            for (MailboxMessage message: messages) {
                storeInArchive(message, archiveOutputStream);
            }
            archiveOutputStream.finish();
        }
    }