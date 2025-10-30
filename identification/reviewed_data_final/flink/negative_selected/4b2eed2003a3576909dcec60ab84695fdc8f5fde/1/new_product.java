	protected Class<? extends Stub<?, ?>> getStubClass() {
		for (Class<?> stubClass : this.getClass().getDeclaredClasses())
			if ((stubClass.getModifiers() & Modifier.STATIC) != 0 && Stub.class.isAssignableFrom(stubClass))
				return (Class<? extends Stub<?, ?>>) stubClass;
		return null;
	}