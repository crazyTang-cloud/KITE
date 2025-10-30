	public static String join(Collection<String> s, String delimiter) {
	    if (s == null) return "";
	    Iterator<String> iter = s.iterator();
		if(!iter.hasNext()){
			return "";
		}
	    StringBuilder builder = new StringBuilder(iter.next());
	    while( iter.hasNext() ){
		    builder.append(delimiter).append(iter.next());
	    }
	    return builder.toString();
	}