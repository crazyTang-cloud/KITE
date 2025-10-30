        public void pack(final OutputStream out) throws IOException, Pack200Exception {
            for (LayoutElement element : body) {
                element.pack(out);
            }
        }