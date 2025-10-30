	MultiTaskSlotLocality getResolvedRootSlot(AbstractID groupId, Collection<TaskManagerLocation> locationPreferences) {
		Preconditions.checkNotNull(locationPreferences);

		final MultiTaskSlotLocality multiTaskSlotLocality;

		if (locationPreferences.isEmpty()) {
			multiTaskSlotLocality = getResolvedRootSlotWithoutLocationPreferences(groupId);
		} else {
			multiTaskSlotLocality = getResolvedRootSlotWithLocationPreferences(groupId, locationPreferences);
		}

		return multiTaskSlotLocality;
	}