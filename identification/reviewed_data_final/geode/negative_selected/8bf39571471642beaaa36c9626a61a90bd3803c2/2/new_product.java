  TXStateProxy getOrSetHostedTXState(TXId key, TransactionMessage msg) {
    TXStateProxy val = this.hostedTXStates.get(key);
    if (val == null) {
      synchronized (this.hostedTXStates) {
        val = this.hostedTXStates.get(key);
        if (val == null && msg.canStartRemoteTransaction()) {
          if (msg.isTransactionDistributed()) {
            val = new DistTXStateProxyImplOnDatanode(this, key, msg.getTXOriginatorClient());
            val.setLocalTXState(new DistTXState(val, true));
          } else {
            val = new TXStateProxyImpl(this, key, msg.getTXOriginatorClient());
            val.setLocalTXState(new TXState(val, true));
          }
          this.hostedTXStates.put(key, val);
        }
      }
    }
    return val;
  }