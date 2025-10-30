        Rule originalRecipientField() {
            return Sequence(
                push(OriginalRecipient.builder()),
                "Original-Recipient", ":",
                ows(),
                addressType(), ACTION(setOriginalAddressType()),
                ows(),
                ";",
                ows(),
                genericAddress(), ACTION(setOriginalGenericAddress()),
                ows(),
                ACTION(buildOriginalRecipient()));
        }