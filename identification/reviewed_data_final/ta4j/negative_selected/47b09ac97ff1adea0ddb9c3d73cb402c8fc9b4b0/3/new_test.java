    public void getLastTrade() {
        assertNull(emptyRecord.getLastTrade());
        assertEquals(new Trade(Order.buyAt(0), Order.sellAt(3)), openedRecord.getLastTrade());
        assertEquals(new Trade(Order.buyAt(7), Order.sellAt(8)), closedRecord.getLastTrade());
    }