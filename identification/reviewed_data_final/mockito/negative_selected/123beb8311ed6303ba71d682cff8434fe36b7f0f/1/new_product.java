    public boolean matches(Invocation candidate) {
        return invocation.getMock() == candidate.getMock()
                && hasSameMethod(candidate)
                && argumentsMatch(candidate);
    }