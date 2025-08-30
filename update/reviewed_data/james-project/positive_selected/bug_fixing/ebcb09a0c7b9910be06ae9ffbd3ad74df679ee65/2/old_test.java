    public void getStorageQuotaShouldCalculateCurrentQuotaWhenUnlimited() throws Exception {
        testee.setCalculateWhenUnlimited(true);
        when(mockedMaxQuotaManager.getMaxStorage(quotaRoot)).thenReturn(Quota.UNLIMITED);
        when(mockedCurrentQuotaManager.getCurrentStorage(quotaRoot)).thenReturn(36L);

        assertThat(testee.getStorageQuota(quotaRoot)).isEqualTo(Quota.quota(36, Quota.UNLIMITED));
    }