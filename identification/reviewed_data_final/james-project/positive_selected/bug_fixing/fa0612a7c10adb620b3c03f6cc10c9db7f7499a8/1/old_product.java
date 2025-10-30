    public Quota<QuotaSize> getStorageQuota(QuotaRoot quotaRoot) throws MailboxException {
        return Quota.quota(
            currentQuotaManager.getCurrentStorage(quotaRoot),
            maxQuotaManager.getMaxStorage(quotaRoot).orElse(QuotaSize.unlimited()));
    }