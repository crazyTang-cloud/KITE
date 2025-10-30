    public void test_connect_cluster() {
        URL url = URL.valueOf("etcd3://127.0.0.1:22379/org.apache.dubbo.registry.RegistryService?backup=127.0.0.1:2379,127.0.0.1:32379");
        JEtcdClientWrapper clientWrapper = new JEtcdClientWrapper(url);
        try {
            clientWrapper.start();
            String path = "/dubbo/org.apache.dubbo.demo.DemoService/providers";
            clientWrapper.createEphemeral(path);
            Assertions.assertTrue(clientWrapper.checkExists(path));
            Assertions.assertFalse(clientWrapper.checkExists(path + "/noneexits"));
            clientWrapper.delete(path);
        } finally {
            clientWrapper.doClose();
        }
    }