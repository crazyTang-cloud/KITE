        public static MessageContent ofTextOnly(String textBody) {
            return new MessageContent(Optional.of(textBody), Optional.empty());
        }