  DistributedSystemMXBean getDSMBean(InternalCache cache) {
    ManagementService managementService = ManagementService.getExistingManagementService(cache);
    return managementService.getDistributedSystemMXBean();
  }