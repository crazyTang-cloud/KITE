    public static <E> TransformedBuffer<E> transformedBuffer(final Buffer<E> buffer,
                                                             final Transformer<? super E, ? extends E> transformer) {
        // throws IAE if buffer or transformer is null
        final TransformedBuffer<E> decorated = new TransformedBuffer<E>(buffer, transformer); 
        if (buffer.size() > 0) {
            @SuppressWarnings("unchecked") // buffer is type <E>
            final
            E[] values = (E[]) buffer.toArray();
            buffer.clear();
            for (final E value : values) {
                decorated.decorated().add(transformer.transform(value));
            }
        }
        return decorated;
    }