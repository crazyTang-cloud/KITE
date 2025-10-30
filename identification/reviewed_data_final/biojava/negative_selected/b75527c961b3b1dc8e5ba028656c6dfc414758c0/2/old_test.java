    public void testSimpleGapPenaltyShortShort() {
        short gop = 10, gep = 4;
        GapPenalty gaps = new SimpleGapPenalty(gop, gep);
        assertEquals(gaps.getOpenPenalty(), gop);
        assertEquals(gaps.getExtensionPenalty(), gep);
        assertEquals(gaps.getType(), GapPenalty.Type.AFFINE);
    }