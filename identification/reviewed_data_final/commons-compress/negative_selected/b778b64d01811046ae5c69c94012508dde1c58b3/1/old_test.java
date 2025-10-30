    public void testHelloWorld() throws Exception {
        final File file = createTempFile("hello", "world.jar");
        try (InputStream in = Segment.class.getResourceAsStream("/pack200/HelloWorld.pack");
                JarOutputStream out = new JarOutputStream(new FileOutputStream(file))) {
            new Segment().unpack(in, out);
        }
        try (JarFile jarFile = new JarFile(file)) {
            final JarEntry entry = jarFile.getJarEntry("org/apache/harmony/archive/tests/internal/pack200/HelloWorld.class");
            assertNotNull(entry);
            final InputStream ours = jarFile.getInputStream(entry);

            final JarFile jarFile2 = new JarFile(new File(Segment.class.getResource("/pack200/hw.jar").toURI()));
            final JarEntry entry2 = jarFile2.getJarEntry("org/apache/harmony/archive/tests/internal/pack200/HelloWorld.class");
            assertNotNull(entry2);

            final InputStream expected = jarFile2.getInputStream(entry2);

            try (BufferedReader reader1 = new BufferedReader(new InputStreamReader(ours));
                    BufferedReader reader2 = new BufferedReader(new InputStreamReader(expected))) {
                String line1 = reader1.readLine();
                String line2 = reader2.readLine();
                int i = 1;
                while (line1 != null || line2 != null) {
                    assertEquals(line2, line1, "Unpacked class files differ ar line " + i);
                    line1 = reader1.readLine();
                    line2 = reader2.readLine();
                    i++;
                }
            }
        }
    }