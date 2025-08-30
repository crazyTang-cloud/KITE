    public static List<MessageRange> toRanges(Collection<MessageUid> uidsCol) {
        List<MessageRange> ranges = new ArrayList<MessageRange>();
        List<MessageUid> uids = new ArrayList<MessageUid>(uidsCol);
        Collections.sort(uids);
        
        long firstUid = 0;
        int a = 0;
        for (int i = 0; i < uids.size(); i++) {
            long u = uids.get(i).asLong();
            if (i == 0) {
                firstUid =  u;
                if (uids.size() == 1) {
                    ranges.add(MessageUid.of(firstUid).toRange());
                }
            } else {
                if ((firstUid + a +1) != u) {
                    ranges.add(MessageRange.range(MessageUid.of(firstUid), MessageUid.of(firstUid + a)));
                    
                    // set the next first uid and reset the counter
                    firstUid = u;
                    a = 0;
                    if (uids.size() <= i +1) {
                        ranges.add(MessageUid.of(firstUid).toRange());
                    }
                } else {
                    a++;
                    // Handle uids which are in sequence. See MAILBOX-56
                    if (uids.size() <= i +1) {
                        ranges.add(MessageRange.range(MessageUid.of(firstUid), MessageUid.of(firstUid + a)));
                        break;
                    } 
                }
            }
        }
        return ranges;
    }