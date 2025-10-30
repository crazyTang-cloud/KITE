    public void testBuilder() {
        LayerManager.Builder underTest = LayerManager.builder();
        NullPointerException npe = assertThrows(NullPointerException.class, () -> underTest.build());
        assertTrue(npe.getMessage().contains("Supplier must not be null"));
        underTest.setSupplier(() -> null).setCleanup(null);
        npe = assertThrows(NullPointerException.class, () -> underTest.build());
        assertTrue(npe.getMessage().contains("Cleanup must not be null"));
        underTest.setCleanup(x -> {
        }).setExtendCheck(null);
        npe = assertThrows(NullPointerException.class, () -> underTest.build());
        assertTrue(npe.getMessage().contains("ExtendCheck must not be null"));

        npe = assertThrows(NullPointerException.class, () -> LayerManager.builder().setSupplier(() -> null).build());
        assertTrue(npe.getMessage().contains("filterSupplier returned null."));

    }