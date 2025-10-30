        public CassandraRabbitMQJamesConfiguration build() {
            String configurationPath = this.configurationPath.orElse(FileSystem.FILE_PROTOCOL_AND_CONF);
            JamesServerResourceLoader directories = new JamesServerResourceLoader(rootDirectory
                .orElseThrow(() -> new MissingArgumentException("Server needs a working.directory env entry")));

            return new CassandraRabbitMQJamesConfiguration(
                configurationPath,
                directories,
                blobStoreConfiguration.orElseGet(Throwing.supplier(
                    () -> BlobStoreConfiguration.parse(
                        new PropertiesProvider(new FileSystemImpl(directories), configurationPath)))));
        }