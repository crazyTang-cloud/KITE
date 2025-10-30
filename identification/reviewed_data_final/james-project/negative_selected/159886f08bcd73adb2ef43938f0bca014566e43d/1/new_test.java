    public void getQuotaRootShouldReturnUserRelatedQuotaRoot() throws Exception {
        assertThat(testee.getQuotaRoot(MAILBOX_PATH)).isEqualTo(QUOTA_ROOT);
    }