    public void encode(SearchResponse response, ImapResponseComposer composer, ImapSession session) throws IOException {
        final long[] ids = response.getIds();
        ModSeq highestModSeq = response.getHighestModSeq();
        composer.untagged();
        composer.message(ImapConstants.SEARCH_RESPONSE_NAME);
        if (ids != null) {
            for (long id : ids) {
                composer.message(id);
            }
        }
        
        // add MODSEQ
        if (highestModSeq != null) {
            composer.openParen();
            composer.message("MODSEQ");
            composer.message(highestModSeq.asLong());
            composer.closeParen();
        }
        composer.end();
    }