    public void test_copyWithReplace() throws Exception {
        RouteRule r = RouteRule.parse("when1 = valueW1 & when3 != valueWx,valueWy & when2 = valueW4,valueW2,valueW3 & when2 != valueWu,valueWv",
        "then2 = valueT2,valueT4,valueT3 & then1 = valueT1");
        
        {
            Map<String, RouteRule.MatchPair> whenCondition = new HashMap<String, RouteRule.MatchPair>();
            RouteRule.MatchPair p = new MatchPair();
            p.matches.add("w1a");
            p.matches.add("w1b");
            p.matches.add("w1c");
            p.unmatches.add("w1-a");
            whenCondition.put("when1", p);
            
            p = new MatchPair();
            p.matches.add("w9a");
            p.matches.add("w9b");
            whenCondition.put("when9", p);
            
            RouteRule c = RouteRule.copyWithReplace(r, whenCondition, null);
            assertEquals(RouteRule.parse("when1 = w1a,w1b,w1c & when1 != w1-a & when9 = w9a,w9b " +
            		" & when3 != valueWx,valueWy & when2 = valueW4,valueW2,valueW3 & when2 != valueWu,valueWv",
            "then2 = valueT2,valueT4,valueT3 & then1 = valueT1"), c);
        }
        {
            Map<String, RouteRule.MatchPair> thenCondition = new HashMap<String, RouteRule.MatchPair>();
            RouteRule.MatchPair p = new MatchPair();
            p.matches.add("t1a");
            p.matches.add("t1b");
            p.matches.add("t1c");
            p.unmatches.add("t1-a");
            thenCondition.put("then1", p);
            
            RouteRule c = RouteRule.copyWithReplace(r, null, thenCondition);
            assertEquals(RouteRule.parse("when1 = valueW1 & when3 != valueWx,valueWy & when2 = valueW4,valueW2,valueW3 & when2 != valueWu,valueWv"
                    , "then2 = valueT2,valueT4,valueT3 & then1 = t1a,t1b,t1c & then1 != t1-a"), c);
        }
    }