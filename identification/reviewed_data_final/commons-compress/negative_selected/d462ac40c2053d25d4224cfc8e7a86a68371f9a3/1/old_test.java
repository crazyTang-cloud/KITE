    public void buildFromLastSplitSegmentThrowsOnNotZipFile() throws IOException {
        thrown.expect(IllegalArgumentException.class);
        final File lastFile = getFile("COMPRESS-477/split_zip_created_by_zip/split_zip_created_by_zip.z01");
        ZipSplitReadOnlySeekableByteChannel.buildFromLastSplitSegment(lastFile);
    }