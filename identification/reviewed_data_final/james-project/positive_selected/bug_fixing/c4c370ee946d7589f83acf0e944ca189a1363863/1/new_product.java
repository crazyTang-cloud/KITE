        public CassandraBlobId forPayload(byte[] payload) {
            Preconditions.checkArgument(payload != null);
            return new CassandraBlobId(DigestUtils.sha256Hex(payload));
        }