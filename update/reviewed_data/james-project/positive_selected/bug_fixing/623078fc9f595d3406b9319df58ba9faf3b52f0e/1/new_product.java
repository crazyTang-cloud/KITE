    BlobStoreFactory provideBlobStoreFactory(PropertiesProvider propertiesProvider,
                                             Provider<CassandraBlobStoreFactory> cassandraBlobStoreFactoryProvider,
                                             Provider<SwiftBlobStoreFactory> swiftBlobStoreFactoryProvider) throws ConfigurationException {
        try {
            Configuration configuration = propertiesProvider.getConfiguration(BLOBSTORE_CONFIGURATION_NAME);
            BlobStoreChoosingConfiguration choosingConfiguration = BlobStoreChoosingConfiguration.from(configuration);
            switch (choosingConfiguration.getImplementation()) {
                case SWIFT:
                    return swiftBlobStoreFactoryProvider.get();
                case CASSANDRA:
                    return cassandraBlobStoreFactoryProvider.get();
                default:
                    throw new RuntimeException(String.format("can not get the right blobstore provider with configuration %s",
                        choosingConfiguration.toString()));
            }
        } catch (FileNotFoundException e) {
            LOGGER.warn("Could not find " + BLOBSTORE_CONFIGURATION_NAME + " configuration file, using cassandra blobstore as the default");
            return cassandraBlobStoreFactoryProvider.get();
        }
    }