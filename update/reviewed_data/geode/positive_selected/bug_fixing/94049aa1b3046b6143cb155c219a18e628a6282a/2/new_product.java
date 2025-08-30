  PrepareBackupRequest createRequest(InternalDistributedMember sender,
      Set<InternalDistributedMember> recipients, int processorId, File targetDir,
      File baselineDir) {
    return new PrepareBackupRequest(sender, recipients, processorId, this, targetDir, baselineDir);
  }