    public static void markVerified(Invocation invocation, CapturesArgumentsFromInvocation wanted) {
        invocation.markVerified();
        wanted.captureArgumentsFrom(invocation);
    }