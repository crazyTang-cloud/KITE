        public ServletBinder serve(String mappingUrl) {
            Preconditions.checkNotNull(mappingUrl);
            Preconditions.checkArgument(!mappingUrl.trim().isEmpty());
            return new ServletBinder(mappingUrl);
        }