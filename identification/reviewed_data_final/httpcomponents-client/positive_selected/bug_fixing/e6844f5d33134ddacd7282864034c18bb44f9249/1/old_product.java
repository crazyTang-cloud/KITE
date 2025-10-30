    public String toString() {
        final StringBuilder buffer = new StringBuilder();
        buffer.append(challengeType).append(" ").append(scheme).append(" ");
        if (value != null) {
            buffer.append(value);
        } else if (params != null) {
            buffer.append(params);
        }
        return buffer.toString();
    }