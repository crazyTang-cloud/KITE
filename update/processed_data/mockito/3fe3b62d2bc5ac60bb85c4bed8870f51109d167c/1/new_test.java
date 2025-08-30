    public void should_know_if_type_is_mockable() throws Exception {
        assertFalse(MockUtil.typeMockabilityOf(FinalClass.class).mockable());
        assertFalse(MockUtil.typeMockabilityOf(int.class).mockable());

        assertTrue(MockUtil.typeMockabilityOf(SomeClass.class).mockable());
        assertTrue(MockUtil.typeMockabilityOf(SomeInterface.class).mockable());
    }