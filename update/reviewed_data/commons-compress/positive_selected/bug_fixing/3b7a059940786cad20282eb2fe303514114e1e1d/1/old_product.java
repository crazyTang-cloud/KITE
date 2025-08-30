    public void addArchiveEntry(ZipArchiveEntry zipArchiveEntry, InputStream payload, int method) throws IOException {
        streamCompressor.deflate(payload, method);
        items.add(new CompressedEntry(zipArchiveEntry, streamCompressor.getCrc32(),
                                      streamCompressor.getBytesWrittenForLastEntry(), method,
                                      streamCompressor.getBytesRead()));
    }