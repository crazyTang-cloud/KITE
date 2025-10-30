	public void testGetResolvedSlotWithLocationPreferences() {
		final TestingAllocatedSlotActions allocatedSlotActions = new TestingAllocatedSlotActions();

		SlotSharingManager slotSharingManager = new SlotSharingManager(
			SLOT_SHARING_GROUP_ID,
			allocatedSlotActions,
			SLOT_OWNER);

		SlotSharingManager.MultiTaskSlot rootSlot1 = slotSharingManager.createRootSlot(
			new SlotRequestId(),
			CompletableFuture.completedFuture(
				new SimpleSlotContext(
					new AllocationID(),
					new LocalTaskManagerLocation(),
					0,
					new SimpleAckingTaskManagerGateway())),
			new SlotRequestId());

		LocalTaskManagerLocation taskManagerLocation = new LocalTaskManagerLocation();
		SlotSharingManager.MultiTaskSlot rootSlot2 = slotSharingManager.createRootSlot(
			new SlotRequestId(),
			CompletableFuture.completedFuture(
				new SimpleSlotContext(
					new AllocationID(),
					taskManagerLocation,
					0,
					new SimpleAckingTaskManagerGateway())),
			new SlotRequestId());

		AbstractID groupId = new AbstractID();

		SlotProfile slotProfile = SlotProfile.preferredLocality(ResourceProfile.UNKNOWN, Collections.singleton(taskManagerLocation));

		Collection<SlotSelectionStrategy.SlotInfoAndResources> slotInfos = slotSharingManager.listResolvedRootSlotInfo(groupId);
		SlotSelectionStrategy.SlotInfoAndLocality slotInfoAndLocality =
			LocationPreferenceSlotSelectionStrategy.INSTANCE.selectBestSlotForProfile(slotInfos, slotProfile).get();
		SlotSharingManager.MultiTaskSlot resolvedRootSlot = slotSharingManager.getResolvedRootSlot(slotInfoAndLocality.getSlotInfo());

		assertNotNull(resolvedRootSlot);
		assertEquals(Locality.LOCAL, slotInfoAndLocality.getLocality());
		assertEquals(rootSlot2.getSlotRequestId(), resolvedRootSlot.getSlotRequestId());

		// occupy the slot
		resolvedRootSlot.allocateSingleTaskSlot(
			new SlotRequestId(),
			ResourceProfile.UNKNOWN,
			groupId,
			slotInfoAndLocality.getLocality());

		slotInfos = slotSharingManager.listResolvedRootSlotInfo(groupId);
		slotInfoAndLocality = LocationPreferenceSlotSelectionStrategy.INSTANCE.selectBestSlotForProfile(slotInfos, slotProfile).get();
		resolvedRootSlot = slotSharingManager.getResolvedRootSlot(slotInfoAndLocality.getSlotInfo());
		assertNotNull(resolvedRootSlot);
		assertNotSame(Locality.LOCAL, (slotInfoAndLocality.getLocality()));
		assertEquals(rootSlot1.getSlotRequestId(), resolvedRootSlot.getSlotRequestId());
	}