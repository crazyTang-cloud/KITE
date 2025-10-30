    public void testCount() throws Exception {
        final File f = File.createTempFile("commons-compress-tarcount", ".tar");
        f.deleteOnExit();
        final OutputStream fos = Files.newOutputStream(f.toPath());

        final ArchiveOutputStream tarOut = ArchiveStreamFactory.DEFAULT
            .createArchiveOutputStream(ArchiveStreamFactory.TAR, fos);

        final File file1 = getFile("test1.xml");
        final TarArchiveEntry sEntry = new TarArchiveEntry(file1, file1.getName());
        tarOut.putArchiveEntry(sEntry);

        try (final InputStream in = Files.newInputStream(file1.toPath())) {
            final byte[] buf = new byte[8192];

            int read = 0;
            while ((read = in.read(buf)) > 0) {
                tarOut.write(buf, 0, read);
            }

        }
        tarOut.closeArchiveEntry();
        tarOut.close();

        assertEquals(f.length(), tarOut.getBytesWritten());
    }