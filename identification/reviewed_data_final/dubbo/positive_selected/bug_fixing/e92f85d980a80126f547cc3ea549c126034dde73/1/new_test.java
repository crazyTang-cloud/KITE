    void testClose() {
        Channel channel = new MockedChannel();
        Request request = new Request(123);
        ExecutorService executor = ExtensionLoader.getExtensionLoader(ExecutorRepository.class)
            .getDefaultExtension().createExecutorIfAbsent(URL.valueOf("dubbo://127.0.0.1:23456"));
        DefaultFuture.newFuture(channel, request, 1000, executor);
        DefaultFuture.closeChannel(channel, 0);
        Assertions.assertFalse(executor.isTerminated());
    }