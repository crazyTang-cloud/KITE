    public void shouldCleanupAllTaskDirectoriesIncludingGlobalOne() {
        directory.directoryForTask(new TaskId(1, 0));
        directory.globalStateDir();

        List<File> files = Arrays.asList(Objects.requireNonNull(appDir.listFiles()));
        assertEquals(2, files.size());

        directory.clean();

        files = Arrays.asList(Objects.requireNonNull(appDir.listFiles()));
        assertEquals(0, files.size());
    }