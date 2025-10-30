        public CassandraBlobId from(String id) {
            Preconditions.checkArgument(!Strings.isNullOrEmpty(id));
            return new CassandraBlobId(id);
        }