    public static AttachmentId forPayloadAndType(byte[] payload, String contentType) {
        Preconditions.checkNotNull(payload);
        Preconditions.checkArgument(!Strings.isNullOrEmpty(contentType));

        return new AttachmentId(computeRawId(payload, contentType));
    }