    private void callableApiWithTestFiles(final CallableConsumerSupplier consumerSupplier, final int compressionLevel) throws Exception {
        final ParallelScatterZipCreator zipCreator;
        final Map<String, byte[]> entries;
        try (ZipArchiveOutputStream zos = new ZipArchiveOutputStream(result)) {
            zos.setEncoding("UTF-8");
            final ExecutorService es = Executors.newFixedThreadPool(1);

            final ScatterGatherBackingStoreSupplier supp = () -> new FileBasedScatterGatherBackingStore(tmp = File.createTempFile("parallelscatter", "n1"));

            zipCreator = new ParallelScatterZipCreator(es, supp, compressionLevel);
            entries = writeTestFilesAsCallable(zipCreator, consumerSupplier.apply(zipCreator));
            zipCreator.writeTo(zos);
        }

        // validate the content of the compressed files
        try (ZipFile zf = new ZipFile(result)) {
            final Enumeration<ZipArchiveEntry> entriesInPhysicalOrder = zf.getEntriesInPhysicalOrder();
            while (entriesInPhysicalOrder.hasMoreElements()) {
                final ZipArchiveEntry zipArchiveEntry = entriesInPhysicalOrder.nextElement();
                try (final InputStream inputStream = zf.getInputStream(zipArchiveEntry)) {
                    final byte[] actual = IOUtils.toByteArray(inputStream);
                    final byte[] expected = entries.remove(zipArchiveEntry.getName());
                    assertArrayEquals(expected, actual, "For " + zipArchiveEntry.getName());
                }
            }
        }
        assertNotNull(zipCreator.getStatisticsMessage());
    }