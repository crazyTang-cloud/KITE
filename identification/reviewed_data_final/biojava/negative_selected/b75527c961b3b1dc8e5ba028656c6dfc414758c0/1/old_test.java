    public void testOpenPenalty() {
        GapPenalty gaps = new SimpleGapPenalty();
        short gop = 27;
        gaps.setOpenPenalty(gop);
        assertEquals(gaps.getOpenPenalty(), gop);
    }