    public void test_create_emerphal_path_then_timeout() {
        String path = "/dubbo/org.apache.dubbo.demo.DemoService/providers";

        URL url = URL.valueOf("etcd3://127.0.0.1:2379/org.apache.dubbo.registry.RegistryService")
                .addParameter(SESSION_TIMEOUT_KEY, 1000);

        JEtcdClientWrapper saved = clientWrapper;

        try {
            clientWrapper = spy(new JEtcdClientWrapper(url));
            clientWrapper.start();

            doAnswer(new Answer() {
                int timeout;

                @Override
                public Object answer(InvocationOnMock invocation) throws Throwable {
                    LockSupport.parkNanos(this, TimeUnit.SECONDS.toNanos(2));
                    if (timeout++ > 0) {
                        throw new TimeoutException();
                    }
                    return null;
                }
            }).when(clientWrapper).keepAlive(anyLong());

            try {
                clientWrapper.createEphemeral(path);
            } catch (IllegalStateException ex) {
                Assertions.assertEquals("failed to create ephereral by path '" + path + "'", ex.getMessage());
            }

        } finally {
            clientWrapper.doClose();
            clientWrapper = saved;
        }
    }