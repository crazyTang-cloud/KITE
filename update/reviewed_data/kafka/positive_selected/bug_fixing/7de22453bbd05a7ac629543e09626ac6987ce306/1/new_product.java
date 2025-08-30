    public void cleanRemovedTasks(final long cleanupDelayMs) {
        final File[] taskDirs = listTaskDirectories();
        if (taskDirs == null || taskDirs.length == 0) {
            return; // nothing to do
        }

        for (File taskDir : taskDirs) {
            final String dirName = taskDir.getName();
            TaskId id = TaskId.parse(dirName);
            if (!locks.containsKey(id)) {
                try {
                    if (lock(id, 0)) {
                        if (time.milliseconds() > taskDir.lastModified() + cleanupDelayMs) {
                            log.info("Deleting obsolete state directory {} for task {} as cleanup delay of {} ms has passed", dirName, id, cleanupDelayMs);
                            Utils.delete(taskDir);
                        }
                    }
                } catch (OverlappingFileLockException e) {
                    // locked by another thread
                } catch (IOException e) {
                    log.error("Failed to lock the state directory due to an unexpected exception", e);
                } finally {
                    try {
                        unlock(id);
                    } catch (IOException e) {
                        log.error("Failed to release the state directory lock");
                    }
                }
            }
        }

    }