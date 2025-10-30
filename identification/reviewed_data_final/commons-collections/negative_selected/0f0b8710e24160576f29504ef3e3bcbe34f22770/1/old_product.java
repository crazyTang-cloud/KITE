    public boolean equals(final Object obj) {
        if (obj instanceof Set) {
            final Set<?> set = (Set<?>) obj;
            return set.containsAll(this) && set.size() == this.size();
        }
        return false;
    }