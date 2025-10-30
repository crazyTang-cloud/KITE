    public void shouldKnowWhenArgumentsMatch() {
        //given
        Invocation invocation = new InvocationBuilder().args("1", 100).toInvocation();
        InvocationMatcher invocationMatcher = new InvocationBuilder().args("1", 100).toInvocationMatcher();

        //when
        boolean match = comparator.argumentsMatch(invocationMatcher, invocation);

        //then
        assertTrue(match);
    }