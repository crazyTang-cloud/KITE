    public void shouldNotRemoveNonTaskDirectoriesAndFiles() throws Exception {
        final File otherDir = TestUtils.tempDirectory(stateDir.toPath(), "foo");
        directory.cleanRemovedTasks();
        assertTrue(otherDir.exists());
    }