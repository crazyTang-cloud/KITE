	public Collection<SlotSelectionStrategy.SlotInfoAndResources> listResolvedRootSlotInfo(@Nullable AbstractID groupId) {
		return resolvedRootSlots
			.values()
			.stream()
				.flatMap((Map<AllocationID, MultiTaskSlot> map) -> map.values().stream())
				.filter((MultiTaskSlot multiTaskSlot) -> !multiTaskSlot.contains(groupId))
				.map((MultiTaskSlot multiTaskSlot) -> {
					SlotInfo slotInfo = multiTaskSlot.getSlotContextFuture().join();
					return new SlotSelectionStrategy.SlotInfoAndResources(
							slotInfo,
							slotInfo.getResourceProfile().subtract(multiTaskSlot.getReservedResources()));
				}).collect(Collectors.toList());
	}