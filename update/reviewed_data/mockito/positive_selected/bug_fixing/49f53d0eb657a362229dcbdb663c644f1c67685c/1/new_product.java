    public static boolean argumentsMatch(InvocationMatcher invocationMatcher, Object[] actualArgs) {
        if (actualArgs.length != invocationMatcher.getMatchers().size()) {
            return false;
        }
        for (int i = 0; i < actualArgs.length; i++) {
            ArgumentMatcher<Object> argumentMatcher = invocationMatcher.getMatchers().get(i);
            Object argument = actualArgs[i];

            if (!matches(argumentMatcher, argument)) {
                return false;
            }
        }
        return true;
    }