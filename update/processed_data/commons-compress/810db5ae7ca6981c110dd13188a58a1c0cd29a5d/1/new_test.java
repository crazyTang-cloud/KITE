    public void testWithE0() throws Exception {
        final File file = createTempFile("simple-e0", ".jar");
        try (InputStream in = Archive.class.getResourceAsStream("/pack200/simple-E0.pack.gz");
                JarOutputStream out = new JarOutputStream(new FileOutputStream(file))) {
            final Archive archive = new Archive(in, out);
            archive.unpack();
        }
    }