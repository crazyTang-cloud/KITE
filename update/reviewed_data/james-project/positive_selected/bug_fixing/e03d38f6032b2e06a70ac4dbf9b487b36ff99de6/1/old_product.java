    public QuotaSizeUsage getCurrentStorage(QuotaRoot quotaRoot) throws MailboxException {
        try {
            return quotaCache.get(quotaRoot).get().size();
        } catch (ExecutionException e) {
            throw new MailboxException("Exception caught", e);
        }
    }