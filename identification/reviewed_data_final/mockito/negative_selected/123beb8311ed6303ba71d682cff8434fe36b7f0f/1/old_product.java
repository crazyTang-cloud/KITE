    public boolean matches(Invocation candidate) {
        return invocation.getMock().equals(candidate.getMock())
                && hasSameMethod(candidate)
                && argumentsMatch(candidate);
    }