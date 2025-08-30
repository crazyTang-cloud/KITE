    public void testCheckForReloadingInReloadingState()
    {
        ReloadingListener l = EasyMock.createMock(ReloadingListener.class);
        EasyMock.expect(detector.isReloadingRequired()).andReturn(Boolean.TRUE);
        expectEvent(l, new MutableObject<ReloadingEvent>());
        EasyMock.replay(detector, l);
        ReloadingController ctrl = createController();
        ctrl.addReloadingListener(l);
        assertTrue("Wrong result (1)", ctrl.checkForReloading(1));
        assertFalse("Wrong result (2)", ctrl.checkForReloading(2));
        EasyMock.verify(detector, l);
    }