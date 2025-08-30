    public void mergeMessageContentShouldReturnMixWhenFirstHtmlOnlyAndSecondTextOnly() {
        MessageContent messageContent1 = MessageContent.ofHtmlOnly(HTML_CONTENT);
        MessageContent messageContent2 = MessageContent.ofTextOnly(TEXT_CONTENT);
        MessageContent expected = new MessageContent(Optional.of(TEXT_CONTENT), Optional.of(HTML_CONTENT));

        MessageContent actual = messageContent1.merge(messageContent2);

        assertThat(actual).isEqualTo(expected);
    }