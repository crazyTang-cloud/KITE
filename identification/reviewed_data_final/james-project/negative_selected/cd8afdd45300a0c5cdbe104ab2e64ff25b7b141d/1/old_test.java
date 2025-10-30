    public void originalRecipientFieldShouldParse() {
        String originalRecipient = "Original-Recipient: rfc822; originalRecipient";
        Parser parser = Parboiled.createParser(MDNReportParser.Parser.class);
        ParsingResult<Object> result = new ReportingParseRunner<>(parser.originalRecipientField()).run(originalRecipient);
        assertThat(result.matched).isTrue();
        assertThat(result.resultValue).isInstanceOf(OriginalRecipient.class);
        assertThat((OriginalRecipient)result.resultValue).isEqualTo(OriginalRecipient.builder().addressType(new AddressType("rfc822")).originalRecipient(Text.fromRawText("originalRecipient")).build());
    }