    public PrimitiveIterator.OfInt getBits(final Shape shape) {
        HashFunctionValidator.checkAreEqual(getHashFunctionIdentity(),
                                            shape.getHashFunctionIdentity());
        // Use optimised iterator for no values
        return buffers.isEmpty() ? NoValuesIterator.INSTANCE : new Iterator(shape);
    }