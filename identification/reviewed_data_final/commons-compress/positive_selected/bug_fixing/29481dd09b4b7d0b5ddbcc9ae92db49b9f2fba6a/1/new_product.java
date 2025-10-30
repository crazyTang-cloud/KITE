    public SevenZArchiveEntry createArchiveEntry(final Path inputPath,
            final String entryName) throws IOException {
        final SevenZArchiveEntry entry = new SevenZArchiveEntry();
        entry.setDirectory(Files.isDirectory(inputPath));
        entry.setName(entryName);
        entry.setLastModifiedDate(new Date(Files.getLastModifiedTime(inputPath).toMillis()));
        return entry;
    }