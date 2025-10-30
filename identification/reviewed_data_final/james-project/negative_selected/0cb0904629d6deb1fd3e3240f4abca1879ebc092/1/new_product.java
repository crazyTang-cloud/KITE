    public static Authenticator of(MetricFactory metricFactory, AuthenticationStrategy... authenticationStrategies) {
        return new Authenticator(ImmutableList.copyOf(authenticationStrategies), metricFactory);
    }