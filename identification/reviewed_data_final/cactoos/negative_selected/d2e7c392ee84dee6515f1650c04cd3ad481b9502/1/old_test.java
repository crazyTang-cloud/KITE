    public void zip() throws Exception {
        final Path dir = this.folder.newFolder().toPath();
        dir.resolve("x/y").toFile().mkdirs();
        Files.write(dir.resolve("x/y/test"), "".getBytes());
        try (final ZipInputStream input = new ZipInputStream(
            new Zip(
                new Directory(dir)
            ).stream()
        )) {
            int cnt = 0;
            ZipEntry entry = input.getNextEntry();
            while (entry != null) {
                ++cnt;
                entry = input.getNextEntry();
            }
            MatcherAssert.assertThat(
                "Can't list files in a directory represented by a path",
                cnt,
                // @checkstyle MagicNumber (1 line)
                Matchers.equalTo(4)
            );
        }
    }