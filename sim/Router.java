/*
 * IRLsim is COPYRIGHTED software.  It is freely available without fee for
 * education, or research, or to non-profit agencies. No cost evaluation
 * licenses are available for commercial users. By obtaining copies of this
 * and other files that comprise IRLsim, you, the Licensee, agree to abide
 * by the following conditions and understandings with respect to the
 * copyrighted software:
 *
 * 1.Permission to use, copy, and modify this software and its documentation
 *   for education, research, and non-profit purposes is hereby granted to
 *   Licensee, provided that the copyright notice, the original author's names
 *   and unit identification, and this permission notice appear on all such
 *   copies, and that no charge be made for such copies. Any entity desiring
 *   permission to incorporate this software into commercial products or to use
 *   it for commercial purposes should contact:
 *
 *   Andreas Terzis
 *   University of California, Los Angeles
 *   Department of Computer Science
 *   4677 Boelter Hall
 *   Los Angeles, CA 90095-1596
 *   terzis@cs.ucla.edu
 *
 * 2.NO REPRESENTATIONS ARE MADE ABOUT THE SUITABILITY OF THE SOFTWARE FOR ANY
 *   PURPOSE. IT IS PROVIDED "AS IS" WITHOUT EXPRESS OR IMPLIED WARRANTY.
 *
 * 3.Neither the software developers, the Internet Research Lab, UCLA, or any
 *   affiliate of the UC system shall be liable for any damages suffered by
 *   Licensee from the use of this software.
 */


import java.awt.*;

class Router extends Node {
  int my_flash;  /* it used to be static and name changed to my_flash to avoid
				  * any conflicts with function flash
				  */
  int rtype;

  final public static int  IROUTER = 0, BROUTER =1;
 
  Router(int id, int domain, int router_type)
  {
    fixed = stat;
    externalID = id;
		domain_num = domain;
		rtype = router_type;
		if (this.rtype == IROUTER) {
				fixedColor = nodeColor = new Color(0, 200, 200);
	  
				System.out.println("Painting Internal Router");
	}
	else {
	  fixedColor = nodeColor = new Color(0,150,150);
	  System.out.println("Painting External Router");
	}

    selectColor = Color.green;
    linked = false;
    my_flash = 0;
  }

  public void paintNode(Graphics g, Node pick, FontMetrics fm, double xscale,
						double yscale, double xoffset, double yoffset) {
	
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
	
	if (this.rtype == IROUTER)
	  router_type = "IR";
	else
	  router_type = "BR";

	w = fm.stringWidth(router_info) + 2;
	int hi = fm.getHeight();
    int h = 2*hi + 2;

	g.fillRect(x - w/2, y - h/2 , w, h);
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
