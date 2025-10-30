    public T previous() {
        final T next = this.listiterator.previous();
        if (next == null) {
            throw new IllegalStateException("Previous item is NULL");
        }
        return next;
    }