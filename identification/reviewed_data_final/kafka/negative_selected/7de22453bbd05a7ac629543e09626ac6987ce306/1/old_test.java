    public void shouldLockGlobalStateDirectory() throws Exception {
        final FileChannel channel = FileChannel.open(new File(directory.globalStateDir(),
                                                              StateDirectory.LOCK_FILE_NAME).toPath(),
                                                     StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        directory.lockGlobalState(1);
        channel.lock();
    }