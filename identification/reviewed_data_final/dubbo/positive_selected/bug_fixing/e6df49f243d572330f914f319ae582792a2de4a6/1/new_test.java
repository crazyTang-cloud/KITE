    public void prefixMatch() {
        StringMatch stringMatch = new StringMatch();
        stringMatch.setPrefix("org.apache.dubbo.rpc.cluster.router.mesh");

        assertTrue(stringMatch.isMatch("org.apache.dubbo.rpc.cluster.router.mesh.test"));
        assertFalse(stringMatch.isMatch("com.alibaba.hsf"));
        assertFalse(stringMatch.isMatch(null));
    }