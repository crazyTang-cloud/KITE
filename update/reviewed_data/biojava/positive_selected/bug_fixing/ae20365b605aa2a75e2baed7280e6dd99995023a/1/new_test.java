    public void testGetAlignedSequencesSArray() {
        List<AlignedSequence<ProteinSequence, AminoAcidCompound>> list = global.getAlignedSequences(query, query,
                target);
        assertEquals(list.size(), 3);
        assertEquals(list.get(0).toString(), "ARND-");
        assertEquals(list.get(1).toString(), "ARND-");
        assertEquals(list.get(2).toString(), "-R-DG");
        list = local.getAlignedSequences(target, query, target);
        assertEquals(list.size(), 3);
        assertEquals(list.get(0).toString(), "R-D");
        assertEquals(list.get(1).toString(), "RND");
        assertEquals(list.get(2).toString(), "R-D");
        list = single.getAlignedSequences(query, query);
        assertEquals(list.size(), 2);
        assertEquals(list.get(0).toString(), "ARND");
        assertEquals(list.get(1).toString(), "ARND");
    }