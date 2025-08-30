    void test() throws InterruptedException, ExecutionException {
        String service = "service";
        String method = "method";
        String address = "localhost:12201";
        DeadlineFuture timeout = DeadlineFuture.newFuture(service, method, address, 10,
            ImmediateEventExecutor.INSTANCE);
        TimeUnit.MILLISECONDS.sleep(20);
        AppResponse timeoutResponse = timeout.get();
        Assertions.assertTrue(timeoutResponse.getException() instanceof StatusRpcException);


        DeadlineFuture success = DeadlineFuture.newFuture(service, method, address, 1000,
            ImmediateEventExecutor.INSTANCE);
        AppResponse response = new AppResponse();
        success.received(TriRpcStatus.OK, () -> response);
        AppResponse response1 = success.get();
        Assertions.assertEquals(response, response1);
    }