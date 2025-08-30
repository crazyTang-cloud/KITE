    public void selectingANonRegisteredProtocolShouldFail() throws Exception {
        repositoryStore.select("proto://repo");
    }