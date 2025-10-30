        public void pack(final OutputStream out) throws IOException, Pack200Exception {
            for (Object element2 : body) {
                final LayoutElement element = (LayoutElement) element2;
                element.pack(out);
            }
        }