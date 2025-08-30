    public ConcurrentTestRunner runSuccessfullyWithin(Duration duration) throws InterruptedException, ExecutionException {
        return run()
            .awaitTermination(duration)
            .assertNoException();
    }