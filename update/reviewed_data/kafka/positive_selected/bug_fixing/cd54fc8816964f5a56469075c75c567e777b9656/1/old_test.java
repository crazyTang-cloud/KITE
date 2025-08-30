    public void testMetadata() {
        EasyMock.expect(configStorage.snapshot()).andReturn(configState1);

        PowerMock.replayAll();

        LinkedHashMap<String, ByteBuffer> serialized = coordinator.metadata();
        assertEquals(1, serialized.size());
        ConnectProtocol.WorkerState state = ConnectProtocol.deserializeMetadata(serialized.get(WorkerCoordinator.DEFAULT_SUBPROTOCOL));
        assertEquals(1, state.offset());

        PowerMock.verifyAll();
    }