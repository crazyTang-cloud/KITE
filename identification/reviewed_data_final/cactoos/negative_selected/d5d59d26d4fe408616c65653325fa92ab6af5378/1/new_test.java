    public final void testParsingIsoFormattedStringToOffsetDateTime() {
        MatcherAssert.assertThat(
            "Can't parse a OffsetDateTime with default/ISO format.",
            new OffsetDateTimeOf("2017-12-13T14:15:16.000000017+01:00").value(),
            Matchers.is(
                OffsetDateTime.of(
                    2017, 12, 13, 14, 15, 16, 17, ZoneOffset.ofHours(1)
                )
            )
        );
    }