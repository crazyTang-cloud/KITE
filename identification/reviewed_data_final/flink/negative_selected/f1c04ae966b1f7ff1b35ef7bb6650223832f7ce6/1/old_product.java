	public boolean nextKey() throws IOException
	{
		// first element
		if (this.next == null) {
			this.next = this.iterator.next(new PactRecord());
			if (this.next != null) {
				this.next.getFieldsInto(this.keyPositions, this.currentKeys);
				this.nextIsFresh = false;
				this.valuesIterator = new ValuesIterator();
				this.valuesIterator.nextIsUnconsumed = true;
				return true;
			} else {
				// empty input, set everything null
				for (int i = 0; i < currentKeys.length; i++) {
					this.currentKeys[i] = null;
				}
				this.valuesIterator = null;
				return false;
			}
		}

		// Whole value-iterator was read and a new key is available.
		if (this.nextIsFresh) {
			this.nextIsFresh = false;
			this.next.getFieldsInto(keyPositions, currentKeys);
			this.valuesIterator.nextIsUnconsumed = true;
			return true;
		}

		// try to move to next key.
		// Required if user code / reduce() method did not read the whole value iterator.
		while (true) {
			if ((this.next = this.iterator.next(this.next)) != null) {
				for (int i = 0; i < this.currentKeys.length; i++) {
					final Key k = this.next.getField(this.keyPositions[i], this.keyClasses[i]);
					if (!this.currentKeys[i].equals(k)) {
						// one of the keys does not match, so we have a new group
						// store the current keys
						this.next.getFieldsInto(this.keyPositions, this.currentKeys);						
						this.nextIsFresh = false;
						this.valuesIterator.nextIsUnconsumed = true;
						return true;
					}
				}
			}
			else {
				for (int i = 0; i < currentKeys.length; i++) {
					this.currentKeys[i] = null;
				}
				this.valuesIterator = null;
				return false;
			}
		}
	}