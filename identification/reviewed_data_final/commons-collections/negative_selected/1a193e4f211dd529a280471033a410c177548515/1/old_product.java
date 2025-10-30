    public void addComposited(final Collection<E>... compositeCollections) {
        for (Collection<E> compositeCollection : compositeCollections) {
            if (compositeCollection != null) {
                all.add(compositeCollection);
            }
        }
    }