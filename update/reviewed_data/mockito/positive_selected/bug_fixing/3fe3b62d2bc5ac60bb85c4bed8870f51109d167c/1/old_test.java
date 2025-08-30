    public void should_know_if_type_is_mockable() throws Exception {
        assertFalse(mockUtil.typeMockabilityOf(FinalClass.class).mockable());
        assertFalse(mockUtil.typeMockabilityOf(int.class).mockable());

        assertTrue(mockUtil.typeMockabilityOf(SomeClass.class).mockable());
        assertTrue(mockUtil.typeMockabilityOf(SomeInterface.class).mockable());
    }