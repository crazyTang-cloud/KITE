    public void buildShouldWork() throws Exception {
        byte[] ics = ByteStreams.toByteArray(ClassLoader.getSystemResourceAsStream("ics/meeting.ics"));
        Calendar calendar = new CalendarBuilder().build(new ByteArrayInputStream(ics));

        MailAddress recipient = MailAddressFixture.ANY_AT_JAMES;
        MailAddress sender = MailAddressFixture.OTHER_AT_JAMES;
        ICAL ical = ICAL.builder()
            .recipient(recipient)
            .sender(sender.asString())
            .from(calendar, ics)
            .build();

        assertThat(ical.getRecipient()).isEqualTo(recipient.asString());
        assertThat(ical.getSender()).isEqualTo(sender.asString());
        assertThat(ical.getUid())
            .contains("f1514f44bf39311568d640727cff54e819573448d09d2e5677987ff29caa01a9e047feb2aab16e43439a608f28671ab7" +
                "c10e754ce92be513f8e04ae9ff15e65a9819cf285a6962bc");
        assertThat(ical.getMethod()).contains("REQUEST");
        assertThat(ical.getRecurrenceId()).isEmpty();
        assertThat(ical.getDtstamp()).contains("20170106T115036Z");
        assertThat(ical.getSequence()).isEqualTo("0");
        assertThat(ical.getIcal()).isEqualTo(new String(ics, "UTF-8"));
    }