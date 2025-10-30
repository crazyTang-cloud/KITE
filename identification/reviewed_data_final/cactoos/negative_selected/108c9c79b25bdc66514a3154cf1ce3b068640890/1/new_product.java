    public int compareTo(final Text other) {
        return new UncheckedScalar<>(
            () -> this.asString().compareTo(other.asString())
        ).value();
    }