    public static StrTokenizer getCSVInstance(final char[] input) {
        StrTokenizer tok = getCSVClone();
        tok.reset(input);
        return tok;
    }