    public Quota getStorageQuota(QuotaRoot quotaRoot) throws MailboxException {
        long maxValue = maxQuotaManager.getMaxStorage(quotaRoot);
        if (maxValue == Quota.UNLIMITED && !calculateWhenUnlimited) {
            return Quota.quota(Quota.UNKNOWN, Quota.UNLIMITED);
        }
        return Quota.quota(currentQuotaManager.getCurrentStorage(quotaRoot), maxValue);
    }