	public CompatibilityResult<T> ensureCompatibility(TypeSerializerConfigSnapshot<?> configSnapshot) {
		if (configSnapshot instanceof EnumSerializerConfigSnapshot) {
			final EnumSerializerConfigSnapshot<T> config = (EnumSerializerConfigSnapshot<T>) configSnapshot;

			if (enumClass.equals(config.getTypeClass())) {

				T[] reorderedEnumConstants = (T[]) Array.newInstance(enumClass, this.values.length);
				Map<T, Integer> rebuiltEnumConstantToOrdinalMap = new HashMap<>(this.values.length);

				List<String> previousEnumConstants = config.getEnumConstants();

				if (previousEnumConstants.size() <= this.values.length) {
					for (int i = 0; i < previousEnumConstants.size(); i++) {
						String previousEnumConstantStr = previousEnumConstants.get(i);

						try {
							// fetch the actual enum, and use it to populate the reconstructed bi-directional map
							T enumConstant = Enum.valueOf(enumClass, previousEnumConstantStr);

							reorderedEnumConstants[i] = enumConstant;
							rebuiltEnumConstantToOrdinalMap.put(enumConstant, i);
						} catch (IllegalArgumentException e) {
							// a previous enum constant no longer exists, and therefore requires migration
							return CompatibilityResult.requiresMigration();
						}
					}
				} else {
					// some enum constants have been removed (because there are
					// fewer constants now), and therefore requires migration
					return CompatibilityResult.requiresMigration();
				}

				// if there are new enum constants, append them to the end
				if (this.values.length > previousEnumConstants.size()) {
					int appendedNewOrdinal = previousEnumConstants.size();
					for (T currentEnumConstant : this.values) {
						if (!rebuiltEnumConstantToOrdinalMap.containsKey(currentEnumConstant)) {
							reorderedEnumConstants[appendedNewOrdinal] = currentEnumConstant;
							rebuiltEnumConstantToOrdinalMap.put(currentEnumConstant, appendedNewOrdinal);
							appendedNewOrdinal++;
						}
					}
				}

				// if we reach here, we can simply reconfigure ourselves to be compatible
				this.values = reorderedEnumConstants;
				this.valueToOrdinal = rebuiltEnumConstantToOrdinalMap;
				return CompatibilityResult.compatible();
			}
		}

		return CompatibilityResult.requiresMigration();
	}