    public Mono<BlobId> save(BucketName bucketName, InputStream data, StoragePolicy storagePolicy) {
        Preconditions.checkNotNull(bucketName);
        Preconditions.checkNotNull(data);
        HashingInputStream hashingInputStream = new HashingInputStream(Hashing.sha256(), data);
        return Mono.using(
            () -> new FileBackedOutputStream(FILE_THRESHOLD),
            fileBackedOutputStream -> saveAndGenerateBlobId(bucketName, hashingInputStream, fileBackedOutputStream),
            Throwing.consumer(FileBackedOutputStream::reset).sneakyThrow(),
            LAZY_RESSOURCE_CLEANUP);
    }