    public static MockitoAssertionError noMoreInteractionsWanted(
            Invocation undesired, List<VerificationAwareInvocation> invocations) {
        ScenarioPrinter scenarioPrinter = new ScenarioPrinter();
        String scenario = scenarioPrinter.print(invocations);

        return new NoInteractionsWanted(
                join(
                        "No interactions wanted here:",
                        new LocationImpl(),
                        "But found this interaction on mock '"
                                + MockUtil.getMockName(undesired.getMock())
                                + "':",
                        undesired.getLocation(),
                        scenario));
    }