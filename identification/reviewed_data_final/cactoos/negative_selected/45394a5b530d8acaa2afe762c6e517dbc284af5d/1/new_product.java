    public T previous() {
        final T prev = this.listiterator.previous();
        if (prev == null) {
            throw new IllegalStateException("Previous item is NULL");
        }
        return prev;
    }