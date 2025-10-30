    public boolean remove(final Hasher hasher) {
        applyAsHasher(hasher, this::decrement);
        return isValid();
    }