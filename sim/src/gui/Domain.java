class Domain{

	IPAddress IP_Prefix;
	int Mask;
	int addresses;

public Domain()
{
	IP_Prefix = new IPAddress();
	Mask = 0;
	addresses = 0;
}

public void setPrefix(long prefix)
{
	IP_Prefix=new IPAddress(prefix);
}

public void setMask(int mask)
{
	Mask=mask;
        String temp="";
        int prefix=(int)(IP_Prefix.toLong());
        int conv=0;
        for (int i=0;i<mask;i++)
		temp=temp+"1";
        for (int i=0;i<32-mask;i++)
		temp=temp+"0";
        for (int i=31;i>=0;i--)
	{
	  	if (prefix/Math.pow(2,i)>=1)
                {
	  	    prefix=prefix-(int)Math.pow(2,i);
		    if (temp.charAt(31-i)=='1')
		    {
			conv=conv*2+1;
		    }
		    else
		    {
		 	conv=conv*2;
		    }
		}
		else
		{
	 	conv=conv*2;
		}
        }
   IP_Prefix.setAddress(conv);
}

public long getPrefix()
{
	return IP_Prefix.toLong();
}

public int getMask()
{
	return Mask;
}

public long generateAddress()
{
	if (addresses<(int)Math.pow(2,Mask))
	{		
   		addresses++;
		return IP_Prefix.toLong()+addresses-1;
	}
	return -1;
}

public String toString()
{
        long q, r;
        String s;
        long na=IP_Prefix.Address;
        q=na/(int)Math.pow(16,3);
        r=na-q*(int)Math.pow(16,3);
        s=new String(q+".");
        q=r/(int)Math.pow(16,2);
        r=r-q*(int)Math.pow(16,2);
        s=s+new String(q+".");
        q=r/16;
        r=r-q*16;
        s=s+new String(q+".");
        s=s+new String(r+"/");
        s=s+Mask;
        return s;
}

public void PrintDomain()   
{                                        
        System.out.println(IP_Prefix.toString()+"/"+Mask);
}

public void ParseDomain(String rest)
{
	rest = IP_Prefix.ParseIPAddress(rest);
	setMask(new Integer(rest).intValue());
}

};
