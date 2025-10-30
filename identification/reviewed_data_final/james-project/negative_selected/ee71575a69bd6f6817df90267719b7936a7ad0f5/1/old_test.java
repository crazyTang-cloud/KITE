    public void fromEncodedShouldReturnDecodedValue() throws Exception {
        assertThat(MailRepositoryUrl.fromEncoded("url%3A%2F%2FmyRepo"))
            .isEqualTo(MailRepositoryUrl.from("url://myRepo"));
    }