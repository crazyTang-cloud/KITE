	public void register(Class<?> javaFunctions) {
		methodFinder: for (Method method : javaFunctions.getDeclaredMethods()) {
			if ((method.getModifiers() & Modifier.STATIC) != 0
				&& JsonNode.class.isAssignableFrom(method.getReturnType())) {
				Class<?>[] parameterTypes = method.getParameterTypes();
				for (int index = 0; index < parameterTypes.length; index++) {
					if (!JsonNode.class.isAssignableFrom(parameterTypes[index])
						&& !(index == parameterTypes.length - 1 && method.isVarArgs() &&
								JsonNode.class.isAssignableFrom(parameterTypes[index].getComponentType())))
						continue methodFinder;
				}

				Function javaFunction = registeredFunctions.get(method.getName());
				if (javaFunction == null)
					registeredFunctions.put(method.getName(), javaFunction = new JavaFunction(method.getName()));
				else if (!(javaFunction instanceof JavaFunction))
					throw new IllegalArgumentException(String.format(
						"a function with the name %s is already registered and not a java function: %s",
						method.getName(), javaFunction));

				((JavaFunction) javaFunction).addSignature(method);
			}
		}
	}