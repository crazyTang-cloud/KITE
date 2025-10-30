    public void authenticationStrategiesShouldNotBeEagerlySubScribed() {
        AtomicBoolean called = new AtomicBoolean(false);

        testee = Authenticator.of(new RecordingMetricFactory(),
            ALLOW,
            req -> Mono.fromRunnable(() -> called.set(true)));
        assertThat(called.get()).isFalse();

        testee.authenticate(mockedRequest).block();

        assertThat(called.get()).isFalse();
    }