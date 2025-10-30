        Optional<InputStream> load(DeletedMessage deletedMessage);
    }

    @VisibleForTesting
    static final String EML_FILE_EXTENSION = ".eml";

    public DeletedMessageZipper() {
        ExtraFieldUtils.register(MessageIdExtraField.class);
        ExtraFieldUtils.register(SizeExtraField.class);
    }

    public void zip(DeletedMessageContentLoader contentLoader, Stream<DeletedMessage> deletedMessages, OutputStream outputStream) throws IOException {
        try (ZipArchiveOutputStream zipOutputStream = newZipArchiveOutputStream(outputStream)) {
            ThrowingConsumer<DeletedMessage> putInZip =
                message -> putMessageToEntry(zipOutputStream, message, contentLoader.load(message));

            deletedMessages.forEach(Throwing.consumer(putInZip).sneakyThrow());

            zipOutputStream.finish();
        }