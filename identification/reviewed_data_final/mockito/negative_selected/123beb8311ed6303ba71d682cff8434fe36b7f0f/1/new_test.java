    public void should_match_varargs_using_any_varargs() throws Exception {
        // given
        mock.varargs("1", "2");
        Invocation invocation = getLastInvocation();
        InvocationMatcher invocationMatcher = new InvocationMatcher(invocation, (List) asList(ANY));

        // when
        boolean match = invocationMatcher.matches(invocation);

        // then
        assertTrue(match);
    }