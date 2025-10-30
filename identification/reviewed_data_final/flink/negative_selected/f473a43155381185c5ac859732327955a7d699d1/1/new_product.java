	public Item<T> insert(final T content, final int rank) {
		this.size++;
		if (this.size == 1)
			this.head = this.tail = new Item<T>(content, rank);
		else if (this.isHigher(rank, this.head.rank)) {
			final Item<T> newHead = new Item<T>(content, rank);
			newHead.linkTo(this.head);
			this.head = newHead;

		} else {
			Item<T> current = this.head;
			while (current.next != null
					&& this.isHigher(current.next.rank, rank))
				current = current.next;
			final Item<T> newElement = new Item<T>(content, rank);
			final Item<T> follower = current.next;
			current.linkTo(newElement);
			newElement.linkTo(follower);
			if (newElement.next == null)
				this.tail = newElement;
		}
		return this.size > this.capacity ? this.removeTail() : null;
	}