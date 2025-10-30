        public FilterBinder filter(String mappingUrl) {
            urlPreconditions(mappingUrl);
            return new FilterBinder(mappingUrl);
        }