    void doBackupWithoutMailboxShouldStoreEmptyBackup() throws Exception {
        Publisher<BlobId> res = backup.backupAccount(USER1);

        assertThatZipFromIdContainsOnly(res);
    }