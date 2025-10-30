    public static MessageMapper.FetchType getFetchType(FetchGroup group) {
        if (group.hasMask(FetchGroup.FULL_CONTENT_MASK)) {
            return MessageMapper.FetchType.Full;
        }
        if (group.hasMask(FetchGroup.MIME_DESCRIPTOR_MASK)) {
            // If we need the mimedescriptor we MAY need the full content later
            // too.
            // This gives us no other choice then request it
            return MessageMapper.FetchType.Full;
        }
        if (group.hasMask(FetchGroup.MIME_CONTENT_MASK)) {
            return MessageMapper.FetchType.Full;
        }
        if (group.hasMask(FetchGroup.MIME_HEADERS_MASK)) {
            return MessageMapper.FetchType.Full;
        }
        if (!group.getPartContentDescriptors().isEmpty()) {
            return MessageMapper.FetchType.Full;
        }

        boolean headers = group.hasMask(FetchGroup.HEADERS_MASK);
        boolean body = group.hasMask(FetchGroup.BODY_CONTENT_MASK);

        if (body && headers) {
            return MessageMapper.FetchType.Full;
        } else if (body) {
            return MessageMapper.FetchType.Body;
        } else if (headers) {
            return MessageMapper.FetchType.Headers;
        } else {
            return MessageMapper.FetchType.Metadata;
        }
    }