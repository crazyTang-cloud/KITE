	public boolean tryPutMail(@Nonnull Runnable letter) {
		final ReentrantLock lock = this.lock;
		lock.lock();
		try {
			if (isFull()) {
				return false;
			} else {
				putInternal(letter);
				return true;
			}
		} finally {
			lock.unlock();
		}
	}