    public Quota<QuotaSize> getStorageQuota(QuotaRoot quotaRoot) throws MailboxException {
        return Quota.<QuotaSize>builder()
            .used(currentQuotaManager.getCurrentStorage(quotaRoot))
            .computedLimit(maxQuotaManager.getMaxStorage(quotaRoot).orElse(QuotaSize.unlimited()))
            .build();
    }