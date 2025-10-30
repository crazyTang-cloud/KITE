    public OutputStream stream() throws Exception {
        if (!this.source.exists()) {
            throw new IOException(
                new FormattedText(
                    "Can not append to %s file. It does not exist",
                    this.source.getAbsolutePath()
                ).asString()
            );
        }
        return Files.newOutputStream(
            this.source.toPath(), StandardOpenOption.APPEND
        );
    }