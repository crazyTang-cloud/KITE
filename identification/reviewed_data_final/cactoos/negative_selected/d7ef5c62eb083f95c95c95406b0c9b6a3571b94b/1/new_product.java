    public String asString() throws IOException {
        String value = this.text.asString();
        for (final Map.Entry<String, String[]> entry : 
            this.replacements().entrySet()) {
            for (final String unicode : entry.getValue()) {
                value = value.replace(unicode, entry.getKey());
            }
        }
        return this.removedNonAscii(value);
    }