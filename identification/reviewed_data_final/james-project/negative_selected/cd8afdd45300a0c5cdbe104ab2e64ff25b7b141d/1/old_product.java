        Rule originalRecipientField() {
            return Sequence(
                push(OriginalRecipient.builder()),
                "Original-Recipient", ":",
                ows(),
                addressType(), ACTION(setAddressType()),
                ows(),
                ";",
                ows(),
                genericAddress(), ACTION(setGenericAddress()),
                ows(),
                ACTION(buildOriginalRecipient()));
        }