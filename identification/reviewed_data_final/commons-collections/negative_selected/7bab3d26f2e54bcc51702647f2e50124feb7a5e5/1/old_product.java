    public boolean addFirst(final E o) {
        addNodeAfter(header, o);
        return true;
    }