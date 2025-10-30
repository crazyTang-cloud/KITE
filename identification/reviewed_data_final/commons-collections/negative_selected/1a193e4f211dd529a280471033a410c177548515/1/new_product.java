    public void addComposited(final Collection<E>... compositeCollections) {
        for (final Collection<E> compositeCollection : compositeCollections) {
            if (compositeCollection != null) {
                all.add(compositeCollection);
            }
        }
    }