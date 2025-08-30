	MultiTaskSlotLocality getResolvedRootSlot(AbstractID groupId, SlotProfile.ProfileToSlotContextMatcher matcher) {
		synchronized (lock) {
			Collection<Set<MultiTaskSlot>> resolvedRootSlotsValues = this.resolvedRootSlots.values();
			return matcher.findMatchWithLocality(
				resolvedRootSlotsValues.stream().flatMap(Collection::stream),
				(MultiTaskSlot multiTaskSlot) -> multiTaskSlot.getSlotContextFuture().join(),
				(MultiTaskSlot multiTaskSlot) -> !multiTaskSlot.contains(groupId),
				MultiTaskSlotLocality::of);
		}
	}