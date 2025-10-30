    protected void process(DistributionManager dm) {
      InternalCache cache = GemFireCacheImpl.getInstance();
      if (cache != null) {
        TXManagerImpl mgr = cache.getTXMgr();
        mgr.removeTransactions(this.txIds, false);
      }
    }