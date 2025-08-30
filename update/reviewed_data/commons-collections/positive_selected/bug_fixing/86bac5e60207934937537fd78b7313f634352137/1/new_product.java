    public boolean merge(final Hasher hasher) {
        applyAsHasher(hasher, this::increment);
        return isValid();
    }