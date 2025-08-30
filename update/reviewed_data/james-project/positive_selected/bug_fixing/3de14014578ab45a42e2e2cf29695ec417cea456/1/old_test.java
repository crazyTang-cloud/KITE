    public void fromGuavaShouldReturnEmptyWhenGuavaIsEmpty() {
        Optional<String> fromGuava = OptionalConverter.fromGuava(com.google.common.base.Optional.<String> absent());

        assertThat(fromGuava).isEmpty();
    }