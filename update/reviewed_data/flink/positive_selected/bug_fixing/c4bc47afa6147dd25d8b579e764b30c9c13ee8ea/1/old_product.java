	public static void recursivelyRegisterType(Class<?> type, ExecutionConfig config) {
		alreadySeen.add(type);
		
		if (type.isPrimitive()) {
			return;
		}
		config.registerKryoType(type);
		addSerializerForType(config, type);

		Field[] fields = type.getDeclaredFields();
		for (Field field : fields) {
			if(Modifier.isStatic(field.getModifiers()) || Modifier.isTransient(field.getModifiers())) {
				continue;
			}
			Type fieldType = field.getGenericType();
			if (fieldType instanceof ParameterizedType) { // field has generics
				ParameterizedType parameterizedFieldType = (ParameterizedType) fieldType;
				for (Type t: parameterizedFieldType.getActualTypeArguments()) {
					if (TypeExtractor.isClassType(t) ) {
						Class<?> clazz = TypeExtractor.typeToClass(t);
						if (!alreadySeen.contains(clazz)) {
							recursivelyRegisterType(TypeExtractor.typeToClass(t), config);
						}
					}
				}
			}
			Class<?> clazz = field.getType();
			if (!alreadySeen.contains(clazz)) {
				recursivelyRegisterType(clazz, config);
			}
		}
	}