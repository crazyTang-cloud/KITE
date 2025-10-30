    public void testStoreProvider() throws ClassNotFoundException {
        String interfaceName = "org.apache.dubbo.metadata.store.zookeeper.ZookeeperMetadataReport4TstService";
        String version = "1.0.0.zk.md";
        String group = null;
        String application = "vic.zk.md";
        ProviderMetadataIdentifier providerMetadataIdentifier = storePrivider(zookeeperMetadataReport, interfaceName, version, group, application);

        List<String> files = zookeeperMetadataReport.zkClient.getChildren(zookeeperMetadataReport.getCategory(providerMetadataIdentifier));
        Assert.assertTrue(!files.isEmpty());

        deletePath(providerMetadataIdentifier, zookeeperMetadataReport);
        files = zookeeperMetadataReport.zkClient.getChildren(zookeeperMetadataReport.getCategory(providerMetadataIdentifier));
        Assert.assertTrue(files.isEmpty());

        providerMetadataIdentifier = storePrivider(zookeeperMetadataReport, interfaceName, version, group, application);
        files = zookeeperMetadataReport.zkClient.getChildren(zookeeperMetadataReport.getCategory(providerMetadataIdentifier));
        Assert.assertTrue(files.size() == 1);
        String result = URL.decode(files.get(0));
        Gson gson = new Gson();
        FullServiceDefinition fullServiceDefinition = gson.fromJson(result, FullServiceDefinition.class);
        Assert.assertEquals(fullServiceDefinition.getParameters().get("paramTest"), "zkTest");
    }