    BlobStoreFactory provideBlobStoreFactory(PropertiesProvider propertiesProvider,
                                             CassandraBlobStoreFactory cassandraBlobStoreFactory,
                                             SwiftBlobStoreFactory swiftBlobStoreFactory) throws ConfigurationException {
        try {
            Configuration configuration = propertiesProvider.getConfiguration(BLOBSTORE_CONFIGURATION_NAME);
            BlobStoreChoosingConfiguration choosingConfiguration = BlobStoreChoosingConfiguration.from(configuration);
            switch (choosingConfiguration.getImplementation()) {
                case SWIFT:
                    return swiftBlobStoreFactory;
                case CASSANDRA:
                    return cassandraBlobStoreFactory;
                default:
                    throw new RuntimeException(String.format("can not get the right blobstore provider with configuration %s",
                        choosingConfiguration.toString()));
            }
        } catch (FileNotFoundException e) {
            LOGGER.warn("Could not find " + BLOBSTORE_CONFIGURATION_NAME + " configuration file, using cassandra blobstore as the default");
            return cassandraBlobStoreFactory;
        }
    }