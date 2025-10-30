    public void deleteContainer(BucketName bucketName) {
        blobStore.deleteContainer(bucketName.asString());
    }