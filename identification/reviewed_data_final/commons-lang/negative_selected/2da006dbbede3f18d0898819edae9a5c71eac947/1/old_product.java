    public boolean translate(final int codepoint, final Writer out) throws IOException {
        // true: It's a surrogate. Write nothing and say we've translated.
        return codepoint >= Character.MIN_SURROGATE && codepoint <= Character.MAX_SURROGATE;
        // It's not a surrogate. Don't translate it.
    }