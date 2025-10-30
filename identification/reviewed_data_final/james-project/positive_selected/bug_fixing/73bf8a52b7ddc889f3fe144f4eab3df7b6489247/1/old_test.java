    void archiveShouldWriteSizeMetadata() throws Exception {
        testee.archive(ImmutableList.of(MESSAGE_1), new FileOutputStream(destination));

        try (ZipFile zipFile = new ZipFile(destination)) {
            assertThatZip(zipFile)
                .containsOnlyEntriesMatching(
                    hasName(MESSAGE_ID_1.serialize())
                        .containsExtraFields(new SizeExtraField(SIZE_1)));
        }
    }