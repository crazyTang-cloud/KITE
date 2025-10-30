    public void stubbing_mismatch() throws Exception {
        //given
        when(mock1.simpleMethod(1)).thenReturn("1");
        mock1.simpleMethod(2);

        //when
        StubbingArgMismatches mismatches = finder.getStubbingArgMismatches((List) asList(mock1, mock2));

        //then
        assertEquals(1, mismatches.size());
    }