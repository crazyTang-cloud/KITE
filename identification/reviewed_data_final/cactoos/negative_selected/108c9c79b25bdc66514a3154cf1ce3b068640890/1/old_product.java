    public int compareTo(final Text other) {
        return new UncheckedScalar<>(
            () -> this.text.asString().compareTo(other.asString())
        ).value();
    }