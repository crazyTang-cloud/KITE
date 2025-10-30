    public static MockitoException delegatedMethodDoesNotExistOnDelegate(
            Method mockMethod, Object mock, Object delegate) {
        return new MockitoException(
                join(
                        "Methods called on mock must exist in delegated instance.",
                        "When calling: " + mockMethod + " on mock: " + MockUtil.getMockName(mock),
                        "no such method was found.",
                        "Check that the instance passed to delegatesTo() is of the correct type or contains compatible methods",
                        "(delegate instance had type: "
                                + delegate.getClass().getSimpleName()
                                + ")"));
    }