    public FieldVector<T> append(T[] in) {
        return new ArrayFieldVector<T>(this, in);
    }