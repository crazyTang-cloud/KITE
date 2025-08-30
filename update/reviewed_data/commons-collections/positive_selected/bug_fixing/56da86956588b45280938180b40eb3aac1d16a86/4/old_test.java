    public void testAdvanceOnCount(int breakAt) {
        Predicate<LayerManager> underTest = LayerManager.ExtendCheck.advanceOnCount(breakAt);
        LayerManager layerManager = testingBuilder().build();
        for (int i = 0; i < breakAt - 1; i++) {
            assertFalse(underTest.test(layerManager), "at " + i);
            layerManager.getTarget().merge(TestingHashers.FROM1);
        }
        assertTrue(underTest.test(layerManager));
    }