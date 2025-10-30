    public void shouldReturnEmptyClusterMetadataIfItHasntBeenBuilt() throws Exception {
        final StreamPartitionAssignor partitionAssignor = new StreamPartitionAssignor();
        final Cluster cluster = partitionAssignor.clusterMetadata();
        assertNotNull(cluster);

    }