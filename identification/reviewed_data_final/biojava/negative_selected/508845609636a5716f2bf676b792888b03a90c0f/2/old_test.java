    void addRemoveExon() throws Exception {
        geneSequence = new GeneSequence(chromosomeSequence, new AccessionID("mygene"),5,150, Strand.POSITIVE);
        geneSequence.addExon(new AccessionID("a"), 20, 50);
        geneSequence.addExon(new AccessionID("c"), 20, 50);
        assertEquals(2, geneSequence.getExonSequences().size());
        geneSequence.removeExon("unknown");
        assertEquals(2, geneSequence.getExonSequences().size());

        geneSequence.removeExon("c");
        assertEquals(1, geneSequence.getExonSequences().size());
    }