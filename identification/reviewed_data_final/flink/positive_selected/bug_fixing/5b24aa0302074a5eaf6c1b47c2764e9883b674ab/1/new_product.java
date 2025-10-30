	public boolean tryPutMail(@Nonnull Runnable letter) throws MailboxStateException {
		final ReentrantLock lock = this.lock;
		lock.lock();
		try {
			if (isFull()) {
				checkPutStateConditions();
				return false;
			} else {
				putTailInternal(letter);
				return true;
			}
		} finally {
			lock.unlock();
		}
	}