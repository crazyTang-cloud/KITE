    public Collection<MailAddress> match(Mail mail) throws MessagingException {
        Collection<MailAddress> finalResult = null;
        Matcher matcher;
        boolean first = true;
        for (Iterator<Matcher> matcherIter = iterator(); matcherIter.hasNext();) {
            matcher = matcherIter.next();
            Collection<MailAddress> result = matcher.match(mail);
            if (result == null) {
                result = new ArrayList<MailAddress>(0);
            }
            // log("Matching with " +
            // matcher.getMatcherConfig().getMatcherName() +
            // " result="+result.toString() );

            if (first) {
                finalResult = result;
                first = false;
            } else {
                // Check if we need to Xor ...
                // if the finalResult and the subsequent result are the same
                // collection, then it contains the same recipients
                // so we can short-circuit building the XOR and return an empty
                // set
                if (finalResult == result) {
                    // the XOR of the same collection is empty
                    finalResult.clear();
                    // log("same collection - so clear");
                } else {
                    // the two results are different collections, so we XOR them
                    // Ensure that the finalResult does not contain recipients
                    // in the result collection
                    MailAddress recipient;
                    for (Object aResult : result) {
                        recipient = (MailAddress) (aResult);
                        if (!finalResult.contains(recipient)) {
                            finalResult.add(recipient);
                        } else {
                            finalResult.remove(recipient);
                        }
                    }
                    recipient = null;
                    // log("xor recipients into new finalResult="+finalResult);
                }
                // basically the finalResult gets replaced with a smaller result
                // otherwise finalResult would have been equal to result (in all
                // cases)
            }
            result = null;
        }
        return finalResult;
    }