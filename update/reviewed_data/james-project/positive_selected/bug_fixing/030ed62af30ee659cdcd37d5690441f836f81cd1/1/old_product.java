        public static MessageContent ofHtmlOnly(String htmlBody) {
            return new MessageContent(Optional.empty(), Optional.of(htmlBody));
        }