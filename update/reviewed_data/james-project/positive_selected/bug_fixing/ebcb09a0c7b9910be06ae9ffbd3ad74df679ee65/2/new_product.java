    public Quota<QuotaSize> getStorageQuota(QuotaRoot quotaRoot) throws MailboxException {
        Optional<QuotaSize> maxValue = maxQuotaManager.getMaxStorage(quotaRoot);
        if (maxValue.filter(QuotaSize::isUnlimited).isPresent() && !calculateWhenUnlimited) {
            return Quota.unknownUsedQuota(QuotaSize.unlimited());
        }
        QuotaSize currentStorage = currentQuotaManager.getCurrentStorage(quotaRoot);
        QuotaSize limit = maxValue.orElse(QuotaSize.unlimited());
        return Quota.quota(currentStorage, limit);
    }