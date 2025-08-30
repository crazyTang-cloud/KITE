    void decodeDatetimeShouldAllowAppleMailPrependsZeroNotSpace() throws Exception {
        assertThat(DecoderUtils.decodeDateTime("09-Apr-2008 15:17:51 +0200").toGMTString())
            .isEqualTo("9 Apr 2008 13:17:51 GMT");
    }