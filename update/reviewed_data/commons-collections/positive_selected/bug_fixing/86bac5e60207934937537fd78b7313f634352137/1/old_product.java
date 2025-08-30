    public void merge(final Hasher hasher) {
        applyAsHasher(hasher, this::increment);
    }