    public void init(final ProcessorContext context,
                     final StateStore root) {
        // open the DB dir
        this.internalProcessorContext = context;
        openDB(context);
        this.batchingStateRestoreCallback = new RocksDBBatchingRestoreCallback(this);

        // value getter should always read directly from rocksDB
        // since it is only for values that are already flushed
        context.register(root, false, this.batchingStateRestoreCallback);
    }