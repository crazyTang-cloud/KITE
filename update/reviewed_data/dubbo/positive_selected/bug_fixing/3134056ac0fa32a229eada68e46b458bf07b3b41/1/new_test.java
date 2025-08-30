    void testNewCall() throws NoSuchMethodException {
        URL url = URL.valueOf("tri://127.0.0.1:9103/" + IGreeter.class.getName());
        Channel channel = Mockito.mock(Channel.class);
        AbstractConnectionClient connectionClient = Mockito.mock(AbstractConnectionClient.class);
        ConnectionManager connectionManager = Mockito.mock(ConnectionManager.class);
        when(connectionManager.connect(any(URL.class), any(ChannelHandler.class)))
                .thenReturn(connectionClient);
        when(connectionClient.getChannel(true))
                .thenReturn(channel);
        when(connectionClient.isConnected()).thenReturn(true);

        ExecutorService executorService = ExecutorRepository.getInstance(url.getOrDefaultApplicationModel())
                .createExecutorIfAbsent(url);
        TripleClientCall call = Mockito.mock(TripleClientCall.class);
        StreamObserver streamObserver = Mockito.mock(StreamObserver.class);
        when(call.start(any(RequestMetadata.class), any(ClientCall.Listener.class)))
                .thenReturn(streamObserver);
        RpcInvocation invocation = new RpcInvocation();
        invocation.setMethodName("test");
        invocation.setArguments(new Object[]{streamObserver, streamObserver});
        TripleInvoker<IGreeter> invoker = new TripleInvoker<>(IGreeter.class, url,
                Identity.MESSAGE_ENCODING, connectionClient, new HashSet<>(), executorService);
        MethodDescriptor echoMethod = new ReflectionMethodDescriptor(
                IGreeter.class.getDeclaredMethod("echo", String.class));
        Assertions.assertTrue(invoker.isAvailable());
        invoker.invokeUnary(echoMethod, invocation, call, new ThreadlessExecutor());
        invoker.destroy();
        Assertions.assertFalse(invoker.isAvailable());
    }