    public Boolean asValue() throws IOException {
        boolean result = true;
        final String str = this.origin.asString();
        for (int pos = 0; pos < str.length(); pos++) {
            if (!Character.isWhitespace(str.charAt(pos))) {
                result = false;
                break;
            }
        }
        return result;
    }