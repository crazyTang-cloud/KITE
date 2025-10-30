    public void getValueWithNullTimeSeries() {
        
        ConstantIndicator<Decimal> constant = new ConstantIndicator<Decimal>(Decimal.TEN);
        assertEquals(Decimal.TEN, constant.getValue(0));
        assertEquals(Decimal.TEN, constant.getValue(100));
        assertNull(constant.getTimeSeries());

        SMAIndicator sma = new SMAIndicator(constant, 10);
        assertEquals(Decimal.TEN, sma.getValue(0));
        assertEquals(Decimal.TEN, sma.getValue(100));
        assertNull(sma.getTimeSeries());
    }