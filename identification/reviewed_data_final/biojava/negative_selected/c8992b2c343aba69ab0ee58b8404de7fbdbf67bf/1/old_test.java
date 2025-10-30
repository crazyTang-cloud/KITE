    public void testGetProteinSequences() throws Exception {
        LinkedHashMap<String, ChromosomeSequence> chromosomeSequenceList = GeneFeatureHelper
                .loadFastaAddGeneFeaturesFromGmodGFF3(new File("src/test/resources/volvox_all.fna"), new File(
                        "src/test/resources/volvox.gff3"), false);
        LinkedHashMap<String, ProteinSequence> proteinSequenceList = GeneFeatureHelper
                .getProteinSequences(chromosomeSequenceList.values());
        // for(ProteinSequence proteinSequence : proteinSequenceList.values()){
        // System.out.println("Output=" + proteinSequence.getSequenceAsString());
        // }
        File tmp = File.createTempFile("volvox_all", "faa");
        tmp.deleteOnExit();
        FastaWriterHelper.writeProteinSequence(tmp, proteinSequenceList.values());
        FileAssert.assertEquals("volvox_all_reference.faa and volvox_all.faa are not equal", new File(
                "src/test/resources/volvox_all_reference.faa"), tmp);
    }