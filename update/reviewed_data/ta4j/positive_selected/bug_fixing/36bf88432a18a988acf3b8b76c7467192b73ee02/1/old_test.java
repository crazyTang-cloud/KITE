    public void testGetTotalReturn() { 
        PeriodicalGrowthRateIndicator gri = new PeriodicalGrowthRateIndicator(this.closePrice, 5);
        double expResult = 0.9564;
        double result = gri.getTotalReturn();
        assertEquals(expResult, result, 0.01);
    }