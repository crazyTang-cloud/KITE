    public void should_deal_with_junit_assertion_error() {
        ArgumentsAreDifferent toBeThrown = new ArgumentsAreDifferent("message", "wanted", "actual");

        doThrow(toBeThrown).when(delegate).verify(null);
        assertThatThrownBy(
                        () -> {
                            impl.verify(null);
                        })
                .isEqualTo(toBeThrown);
    }