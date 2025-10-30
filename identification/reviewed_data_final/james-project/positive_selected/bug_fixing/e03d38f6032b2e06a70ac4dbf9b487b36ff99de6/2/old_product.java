    public QuotaCountUsage getCurrentMessageCount(QuotaRoot quotaRoot) throws MailboxException {
        try {
            return quotaCache.get(quotaRoot).get().count();
        } catch (ExecutionException e) {
            throw new MailboxException("Exception caught", e);
        }
    }