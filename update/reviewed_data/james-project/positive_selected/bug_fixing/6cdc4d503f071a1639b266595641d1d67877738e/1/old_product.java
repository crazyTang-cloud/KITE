        public Builder from(Calendar calendar) {
            this.ical = calendar.toString();
            VEvent vevent = (VEvent) calendar.getComponent("VEVENT");
            this.uid = optionalOf(vevent.getUid());
            this.method = optionalOf(calendar.getMethod());
            this.recurrenceId = optionalOf(vevent.getRecurrenceId());
            this.sequence = optionalOf(vevent.getSequence());
            this.dtstamp = optionalOf(vevent.getDateStamp());
            return this;
        }