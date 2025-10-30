    public void testDuplicateEntry() throws Exception {
        File archive = getFile("COMPRESS-227.zip");
        zf = new ZipFile(archive);

        ZipArchiveEntry ze = zf.getEntry("test1.txt");
        assertNotNull(ze);
        assertNotNull(zf.getInputStream(ze));

        int numberOfEntries = 0;
        for (Iterator<ZipArchiveEntry> it = zf.getEntries("test1.txt");
             it.hasNext(); ) {
            numberOfEntries++;
            ze = it.next();
            assertNotNull(zf.getInputStream(ze));
        }
        assertEquals(2, numberOfEntries);
    }