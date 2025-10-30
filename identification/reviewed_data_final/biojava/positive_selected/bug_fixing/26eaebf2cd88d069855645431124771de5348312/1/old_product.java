    public boolean equals(Object o){
        if (!(o instanceof Hsp)) return false;
        Hsp other = (Hsp)o;
        //if (this.getRepresentationString()==null || other.getRepresentationString()==null) return false;
        
        return o.hashCode() == this.hashCode();
    }