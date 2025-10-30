    public void should_know_if_type_is_mockable() throws Exception {
        Assertions.assertThat(MockUtil.typeMockabilityOf(FinalClass.class, null).mockable())
                .isEqualTo(Plugins.getMockMaker().isTypeMockable(FinalClass.class).mockable());

        assertFalse(MockUtil.typeMockabilityOf(int.class, null).mockable());

        assertTrue(MockUtil.typeMockabilityOf(SomeClass.class, null).mockable());
        assertTrue(MockUtil.typeMockabilityOf(SomeInterface.class, null).mockable());
    }