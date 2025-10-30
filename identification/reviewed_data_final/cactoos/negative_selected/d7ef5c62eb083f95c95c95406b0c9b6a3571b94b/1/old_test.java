    public void asciiMappingTest() throws IOException {
        MatcherAssert.assertThat(
            "Can't transliterate an UTF-8 value to ASCII.",
            new AsciiText("áéíóúñäëïöüج°¹ắβდفλж©Ǎẞª!|·$%&?¿*^Ç¨€").asString(),
            Matchers.equalTo("aeiounaeeioeuej01abdflzh(c)ASSa!|·$%&?¿*^C¨€")
        );
    } 