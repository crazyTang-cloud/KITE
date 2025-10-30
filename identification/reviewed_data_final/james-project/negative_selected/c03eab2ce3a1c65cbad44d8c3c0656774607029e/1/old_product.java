        public Builder add(Field field) {
            Preconditions.checkNotNull(field);
            String headerName = field.getName().toLowerCase();
            String headerValue = field.getBody();
            headers.put(headerName, DecoderUtil.decodeEncodedWords(headerValue, DecodeMonitor.SILENT));
            handleSpecificHeader(headerName, headerValue);
            return this;
        }