    public static String toEncodedString(byte[] bytes, Charset charset) throws UnsupportedEncodingException {
        return new String(bytes, charset != null ? charset : Charset.defaultCharset());
    }