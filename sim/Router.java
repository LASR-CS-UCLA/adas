
import java.awt.*;

class Router extends Node {
  int my_flash;  /* it used to be static and name changed to my_flash to avoid
				  * any conflicts with function flash
				  */
  int rtype;
  int domain_type;
  final public static int  IROUTER = 0, BROUTER =1;
  Router(int id, int domaintype, int domain, int router_type)
  {
    fixed = stat;
    externalID = id;
		domain_num = domain;
		domain_type = domaintype;
		rtype = router_type;
		if (this.rtype == IROUTER) {
				fixedColor = nodeColor = new Color(0, 200, 200);
	  
	}
	else {
	  fixedColor = nodeColor = new Color(0,150,150);
	}

    selectColor = Color.green;
    linked = false;
    my_flash = 0;
  }

  public void paintNode(Graphics g, Node pick, FontMetrics fm, double xscale,
						double yscale, double xoffset, double yoffset, boolean visible) {
	
	String router_type, router_info;
	int w;
	int x = (int) (((double) this.x * xscale) + xoffset);
    int y = (int) (((double) this.y * yscale) + yoffset);
    g.setColor((this == pick) ? selectColor :
	       (fixed ? fixedColor : nodeColor));
    
	router_info = new String("");
	router_type = new String("");

	router_info = new Integer(externalID).toString();
	router_info += ",";
	router_info += new Integer(domain_num).toString();
	router_info += ",";
        if (domain_type==1)
		router_info += "S";
	else
		router_info += "T";
	
	if (this.rtype == IROUTER)
	  router_type = "IR";
	else
	  router_type = "BR";

	w = fm.stringWidth(router_info) + 2;
	int hi = fm.getHeight();
    int h = 2*hi + 2;
    if (!visible)
        {
                g.clearRect(x - w/2, y - h/2 , w, h);
                return;
        }
    if (domain_num<10)
    	g.setColor(colors[domain_num]);
    if (this.rtype == BROUTER) 
        g.setColor(Color.black);
    g.fillRect(x - w/2, y - h/2 , w, h);
    if (this.rtype == BROUTER) 
        g.setColor(Color.white);
    else
    	g.setColor(Color.black);
    g.drawRect(x - w/2, y - h / 2, w, h);
    g.drawString(router_type, x-(w-2)/2, y + hi);
    g.drawString(router_info, x-(w-2)/2, y);
  }

  private void flash(Graphics g, int w, int h, int x, int y ) //int action)
  {

  }
  
  public boolean isRouter() {
	if (this.rtype == IROUTER)
	  return true;
	else
	  return false;
  }

  public boolean isSender() {
    return false;
  }

  public boolean isReceiver() {
    return false;
  }

  public boolean isBRouter() {
	if (this.rtype == IROUTER)
	  return false;
	else
	  return true;
  }

	public boolean isBB() {
		return false;
	}

  public boolean okAddLink() {
    return true;
  }

}
// END OF class Router
