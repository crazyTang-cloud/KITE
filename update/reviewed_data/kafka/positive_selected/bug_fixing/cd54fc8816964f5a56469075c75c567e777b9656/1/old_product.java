    public LinkedHashMap<String, ByteBuffer> metadata() {
        LinkedHashMap<String, ByteBuffer> metadata = new LinkedHashMap<>();
        configSnapshot = configStorage.snapshot();
        ConnectProtocol.WorkerState workerState = new ConnectProtocol.WorkerState(restUrl, configSnapshot.offset());
        metadata.put(DEFAULT_SUBPROTOCOL, ConnectProtocol.serializeMetadata(workerState));
        return metadata;
    }