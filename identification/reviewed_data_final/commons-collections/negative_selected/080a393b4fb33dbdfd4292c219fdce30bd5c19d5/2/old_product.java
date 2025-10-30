    public boolean remove(Hasher hasher) {
        applyAsHasher(hasher, this::decrement);
        return isValid();
    }