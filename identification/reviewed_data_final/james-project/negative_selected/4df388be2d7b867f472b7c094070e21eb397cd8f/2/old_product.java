        public FilterBinder filter(String mappingUrl) {
            Preconditions.checkNotNull(mappingUrl);
            Preconditions.checkArgument(!mappingUrl.trim().isEmpty());
            return new FilterBinder(mappingUrl);
        }