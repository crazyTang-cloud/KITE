        public Builder from(Calendar calendar, byte[] originalEvent) {
            this.ical = new String(originalEvent, Charsets.UTF_8);
            VEvent vevent = (VEvent) calendar.getComponent("VEVENT");
            this.uid = optionalOf(vevent.getUid());
            this.method = optionalOf(calendar.getMethod());
            this.recurrenceId = optionalOf(vevent.getRecurrenceId());
            this.sequence = optionalOf(vevent.getSequence());
            this.dtstamp = optionalOf(vevent.getDateStamp());
            return this;
        }