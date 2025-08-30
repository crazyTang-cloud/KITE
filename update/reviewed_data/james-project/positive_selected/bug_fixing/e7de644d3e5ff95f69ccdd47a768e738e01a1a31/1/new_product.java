    public ParsedContent extractContent(InputStream inputStream, ContentType contentType) throws Exception {
        if (inputStream == null || contentType == null) {
            return ParsedContent.empty();
        }
        if (contentType.mimeType().equals(TEXT_HTML)) {
            return parseHtmlContent(inputStream);
        }
        if (contentType.mimeType().equals(TEXT_PLAIN)) {
            return parsePlainTextContent(inputStream);
        }
        return ParsedContent.empty();
    }