    public synchronized void initialize() {
        if (!initialized.compareAndSet(false, true)) {
            return;
        }

        getApplicationModel().initFrameworkExts();

        startConfigCenter();

        loadConfigsFromProps();

        checkGlobalConfigs();

        // @since 2.7.8
        startMetadataCenter();

        initMetadataService();

        if (logger.isInfoEnabled()) {
            logger.info(NAME + " has been initialized!");
        }
    }