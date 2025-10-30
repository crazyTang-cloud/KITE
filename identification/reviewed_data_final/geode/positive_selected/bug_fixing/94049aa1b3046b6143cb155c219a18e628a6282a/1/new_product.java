  PrepareBackup createPrepareBackup(InternalDistributedMember member, InternalCache cache,
      File targetDir, File baselineDir) {
    return new PrepareBackup(member, cache, targetDir, baselineDir);
  }