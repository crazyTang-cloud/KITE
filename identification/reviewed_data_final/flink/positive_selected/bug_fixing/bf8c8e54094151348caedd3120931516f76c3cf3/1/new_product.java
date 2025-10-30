	public Serializable getState(ClassLoader userCodeClassLoader) throws Exception {
		if (!stateFetched()) {
			ObjectInputStream stream = new InstantiationUtil.ClassLoaderObjectInputStream(getInputStream(), userCodeClassLoader);
			try {
				state = (Serializable) stream.readObject();
			} finally {
				stream.close();
			}
		}
		return state;
	}