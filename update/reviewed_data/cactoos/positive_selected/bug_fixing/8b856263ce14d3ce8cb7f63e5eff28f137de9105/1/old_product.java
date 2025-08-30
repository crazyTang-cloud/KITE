        public OutputStream stream() throws IOException {
            if (this.origin == null) {
                throw new IOException("NULL instead of a valid output");
            }
            final OutputStream stream = this.origin.stream();
            if (stream == null) {
                throw new IOException("NULL instead of a valid stream");
            }
            return stream;
        }