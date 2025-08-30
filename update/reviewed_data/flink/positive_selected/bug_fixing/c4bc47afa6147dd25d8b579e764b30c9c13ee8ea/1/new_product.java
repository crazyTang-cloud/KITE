	public static void recursivelyRegisterType(Class<?> type, ExecutionConfig config, Set<Class<?>> alreadySeen) {
		// don't register or remember primitives
		if (type == null || type.isPrimitive() || type == Object.class) {
			return;
		}
		
		// prevent infinite recursion for recursive types
		if (!alreadySeen.add(type)) {
			return;
		}
		
		if (type.isArray()) {
			recursivelyRegisterType(type.getComponentType(), config, alreadySeen);
		}
		else {
			config.registerKryoType(type);
			checkAndAddSerializerForTypeAvro(config, type);
	
			Field[] fields = type.getDeclaredFields();
			for (Field field : fields) {
				if (Modifier.isStatic(field.getModifiers()) || Modifier.isTransient(field.getModifiers())) {
					continue;
				}
				Type fieldType = field.getGenericType();
				recursivelyRegisterGenericType(fieldType, config, alreadySeen);
			}
		}
	}