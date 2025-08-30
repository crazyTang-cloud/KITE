    public ConcurrentTestRunner runSuccessfullyWithin(long time, TimeUnit unit) throws InterruptedException, ExecutionException {
        return run()
            .awaitTermination(time, unit)
            .assertNoException();
    }