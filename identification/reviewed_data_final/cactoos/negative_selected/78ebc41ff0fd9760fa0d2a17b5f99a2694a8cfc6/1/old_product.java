    public Boolean asValue() throws IOException {
        boolean result = true;
        final String str = this.origin.asString();
        for (int i = 0; i < str.length(); i++) {
            if (!Character.isWhitespace(str.charAt(i))) {
                result = false;
                break;
            }
        }
        return result;
    }