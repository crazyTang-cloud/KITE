    public static AttachmentId forPayloadAndType(byte[] payload, String contentType) {
        Preconditions.checkArgument(payload != null);
        Preconditions.checkArgument(!Strings.isNullOrEmpty(contentType));

        return new AttachmentId(computeRawId(payload, contentType));
    }