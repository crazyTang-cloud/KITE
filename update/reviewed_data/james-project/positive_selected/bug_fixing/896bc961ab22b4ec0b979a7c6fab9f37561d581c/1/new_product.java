    public List<MessageAttachment> retrieveAttachments(InputStream fullContent) throws MimeException, IOException {
        Body body = new DefaultMessageBuilder()
                .parseMessage(fullContent)
                .getBody();
        try {
            if (body instanceof Multipart) {
                return listAttachments((Multipart)body);
            } else {
                return ImmutableList.of();
            }
        } finally {
            body.dispose();
        }
    }