    public void extractNonExistSpecifiedFile() throws Exception {
        try (SevenZFile sevenZFile = new SevenZFile(getFile("COMPRESS-256.7z"))) {
            SevenZFile anotherSevenZFile = new SevenZFile(getFile("bla.7z"));
            for(SevenZArchiveEntry nonExistEntry : anotherSevenZFile.getEntries()) {
                thrown.expect(IllegalArgumentException.class);
                sevenZFile.getInputStream(nonExistEntry);
            }
        }
    }