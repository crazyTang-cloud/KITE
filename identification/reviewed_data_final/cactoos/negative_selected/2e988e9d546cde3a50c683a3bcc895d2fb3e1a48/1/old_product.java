    public byte[] asBytes() throws IOException {
        try (final ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            final InputStream stream = new TeeInput(
                this.source,
                new OutputStreamAsOutput(baos)
            ).stream();
            final byte[] buf = new byte[this.size];
            while (true) {
                if (stream.read(buf) != buf.length) {
                    break;
                }
            }
            return baos.toByteArray();
        }
    }