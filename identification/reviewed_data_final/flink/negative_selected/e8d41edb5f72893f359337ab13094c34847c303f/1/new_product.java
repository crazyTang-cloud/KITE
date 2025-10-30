		public void setClosureMode(ClosureMode closureMode) {
			if (closureMode == null)
				throw new NullPointerException("closureMode must not be null");

			this.closureMode = closureMode;
		}