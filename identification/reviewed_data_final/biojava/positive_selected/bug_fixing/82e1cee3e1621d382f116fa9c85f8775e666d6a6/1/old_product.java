    static String expandPathUrlTemplate(String ccdId) {
        Matcher m = CCD_ID_TEMPLATE_REGEX.matcher(chemCompPathUrlTemplate);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String repString = ccdId;
            int numCaptures = m.groupCount();
            if (numCaptures == 0) {
                // no substringing
                repString = ccdId;
            } else if (numCaptures == 1) {
                // TODO deal with out of bounds
                // left/right substring
                int idx = Integer.parseInt(m.group(0));
                if (idx < 0) {
                    // right substring
                    repString = ccdId.substring(ccdId.length() + idx);
                } else {
                    // left substring
                    repString = ccdId.substring(0, idx);
                }
            } else if (numCaptures == 2) {
                // TODO deal with out of bounds
                // start and end index
                int begIdx = Integer.parseInt(m.group(0));
                int endIdx = Integer.parseInt(m.group(1));
                repString = ccdId.substring(begIdx, endIdx);
            }
            // TODO implement
            //m.appendReplacement(sb, repString);
        }
        return null;
    }