    public InputStream stream() throws Exception {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (final ZipOutputStream zip = new ZipOutputStream(out)) {
            for (final Path path : this.origin) {
                final File file = path.toFile();
                final ZipEntry entry = new ZipEntry(
                    file.getPath()
                );
                zip.putNextEntry(entry);
                if (file.isFile()) {
                    try (
                        final FileInputStream input = new FileInputStream(file)
                    ) {
                        zip.write(new BytesOf(new InputOf(input)).asBytes());
                    }
                }
                zip.closeEntry();
            }
        }
        return new ByteArrayInputStream(out.toByteArray());
    }