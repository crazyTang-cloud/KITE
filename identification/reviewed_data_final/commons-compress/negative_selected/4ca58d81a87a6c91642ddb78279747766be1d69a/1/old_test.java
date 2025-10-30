    public void testPassFiles() throws IOException, URISyntaxException,
            Pack200Exception {
        // Don't pass any
        in = new JarFile(new File(Archive.class.getResource(
                "/pack200/sqlUnpacked.jar").toURI()));
        final File file0 = File.createTempFile("sql", ".pack");
        file0.deleteOnExit();
        out = new FileOutputStream(file0);
        PackingOptions options = new PackingOptions();
        options.setGzip(false);
        Archive archive = new Archive(in, out, options);
        archive.pack();
        in.close();
        out.close();

        // Pass one file
        in = new JarFile(new File(Archive.class.getResource(
                "/pack200/sqlUnpacked.jar").toURI()));
        file = File.createTempFile("sql", ".pack");
        file.deleteOnExit();
        out = new FileOutputStream(file);
        options = new PackingOptions();
        options.setGzip(false);
        options.addPassFile("bin/test/org/apache/harmony/sql/tests/java/sql/DatabaseMetaDataTest.class");
        assertTrue(options
                .isPassFile("bin/test/org/apache/harmony/sql/tests/java/sql/DatabaseMetaDataTest.class"));
        archive = new Archive(in, out, options);
        archive.pack();
        in.close();
        out.close();

        // Pass a whole directory
        in = new JarFile(new File(Archive.class.getResource(
                "/pack200/sqlUnpacked.jar").toURI()));
        final File file2 = File.createTempFile("sql", ".pack");
        file2.deleteOnExit();
        out = new FileOutputStream(file2);
        options = new PackingOptions();
        options.setGzip(false);
        options.addPassFile("bin/test/org/apache/harmony/sql/tests/java/sql");
        assertTrue(options
                .isPassFile("bin/test/org/apache/harmony/sql/tests/java/sql/DatabaseMetaDataTest.class"));
        assertFalse(options
                .isPassFile("bin/test/org/apache/harmony/sql/tests/java/sqldata/SqlData.class"));
        archive = new Archive(in, out, options);
        archive.pack();
        in.close();
        out.close();

        assertTrue(file.length() > file0.length(),
                "If files are passed then the pack file should be larger");
        assertTrue(file2.length() > file.length(),
                "If more files are passed then the pack file should be larger");

        // now unpack
        final File file3 = File.createTempFile("sql", ".jar");
        file3.deleteOnExit();
        final InputStream in2 = new FileInputStream(file);
        final JarOutputStream out2 = new JarOutputStream(new FileOutputStream(file3));
        org.apache.commons.compress.harmony.unpack200.Archive u2archive = new org.apache.commons.compress.harmony.unpack200.Archive(
                in2, out2);
        u2archive.unpack();

        final File compareFile = new File(Archive.class.getResource("/pack200/sqlUnpacked.jar").toURI());
        try (JarFile jarFile = new JarFile(file3);
                JarFile jarFile2 = new JarFile(compareFile)) {
            // Check that both jars have the same entries
            compareJarEntries(jarFile, jarFile2);
        }
        // now unpack the file with lots of passed files
        final File file4 = File.createTempFile("sql", ".jar");
        file4.deleteOnExit();
        try (InputStream in3 = new FileInputStream(file2); JarOutputStream out3 = new JarOutputStream(new FileOutputStream(file4))) {
            u2archive = new org.apache.commons.compress.harmony.unpack200.Archive(in3, out3);
            u2archive.unpack();
        }
        try (JarFile jarFile = new JarFile(file4); JarFile jarFile2 = new JarFile(compareFile)) {
            compareJarEntries(jarFile, jarFile2);
        }
    }