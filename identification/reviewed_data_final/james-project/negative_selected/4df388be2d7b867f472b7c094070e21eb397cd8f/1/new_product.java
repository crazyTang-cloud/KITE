        public ServletBinder serve(String mappingUrl) {
            urlPreconditions(mappingUrl);
            return new ServletBinder(mappingUrl);
        }