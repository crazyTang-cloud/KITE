    public boolean addFirst(final E e) {
        addNodeAfter(header, e);
        return true;
    }