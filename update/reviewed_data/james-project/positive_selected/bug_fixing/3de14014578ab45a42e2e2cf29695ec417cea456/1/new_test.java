    public void fromGuavaShouldReturnEmptyWhenGuavaIsEmpty() {
        Optional<String> fromGuava = OptionalConverter.fromGuava(Optional.<String> empty());

        assertThat(fromGuava).isEmpty();
    }