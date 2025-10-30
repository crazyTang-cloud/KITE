    public static MetadataReportService instance(Supplier<URL> loadServiceStoreUrl) {
        if (metadataReportService == null) {
            synchronized (lock) {
                if (metadataReportService == null) {
                    URL serviceStoreURL = loadServiceStoreUrl.get();
                    if (serviceStoreURL == null) {
                        return null;
                    }
                    metadataReportService = new MetadataReportService(serviceStoreURL);
                }
            }
        }
        return metadataReportService;
    }