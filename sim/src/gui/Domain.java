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
        long prefix = IP_Prefix.toLong();
        long conv = (long)(Math.pow(256,3)-1);
	conv = conv << (32-mask);
	prefix = prefix & conv;
   	IP_Prefix.setAddress(prefix);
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
