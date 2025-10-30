    void decodeDatetimeShouldAllowAppleMailPrependsZeroNotSpace() throws Exception {
        LocalDateTime localDateTime = DecoderUtils.decodeDateTime("09-Apr-2008 15:17:51 +0200");
        assertThat(ZonedDateTime.of(localDateTime, ZoneId.systemDefault())
                .withZoneSameInstant(ZoneId.of("GMT"))
                .format(DateTimeFormatter.ofPattern("dd MMM YYYY HH:mm:ss VV", Locale.US)))
            .isEqualTo("09 Apr 2008 13:17:51 GMT");
    }