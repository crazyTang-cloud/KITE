  PrepareBackupRequest createRequest(InternalDistributedMember sender,
      Set<InternalDistributedMember> recipients, int processorId) {
    return new PrepareBackupRequest(sender, recipients, processorId, this);
  }