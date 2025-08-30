    public ParsedContent extractContent(InputStream inputStream, String contentType, String fileName) throws Exception {
        ContentAndMetadata contentAndMetadata = convert(tikaHttpClient.rmetaAsJson(inputStream, contentType));
        return new ParsedContent(contentAndMetadata.getContent(), contentAndMetadata.getMetadata());
    }