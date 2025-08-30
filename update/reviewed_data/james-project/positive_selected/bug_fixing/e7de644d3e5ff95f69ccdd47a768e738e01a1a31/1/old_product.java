    public ParsedContent extractContent(InputStream inputStream, String contentType) throws Exception {
        if (inputStream == null || contentType == null) {
            return ParsedContent.empty();
        }
        if (contentType.equals("text/html")) {
            return parseHtmlContent(inputStream);
        }
        if (contentType.equals("text/plain")) {
            return parsePlainTextContent(inputStream);
        }
        return ParsedContent.empty();
    }