        void noExonsIntronsOrTranscripts() {
            assertEquals(0, geneSequence.getExonSequences().size());
            assertEquals(0, geneSequence.getIntronSequences().size());
            assertEquals(0, geneSequence.getTranscripts().size());
        }