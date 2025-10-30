    String getCategory(MetadataIdentifier metadataIdentifier) {
        return toRootDir() + metadataIdentifier.getFilePathKey();
    }