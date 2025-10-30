	public Map<String, String> getAllVariables() {
		if (variables == null) { // avoid synchronization for common case
			synchronized (this) {
				if (variables == null) {
					if (parent != null) {
						variables = parent.getAllVariables();
					} else { // this case should only be true for mock groups
						variables = new HashMap<>();
					}
				}
			}
		}
		return variables;
	}