    public void prefixMatch() {
        StringMatch stringMatch = new StringMatch();
        stringMatch.setPrefix("org.apache.dubbo.rpc.cluster.router.mesh");

        assertTrue(StringMatch.isMatch(stringMatch, "org.apache.dubbo.rpc.cluster.router.mesh.test"));
        assertFalse(StringMatch.isMatch(stringMatch, "com.alibaba.hsf"));
        assertFalse(StringMatch.isMatch(stringMatch, null));
    }