
import java.awt.*;

class BB extends Node {
	int my_flash; 
BB(int id, int domain)
  {
    fixed = stat;
    externalID = id;
		domain_num = domain;
		fixedColor = nodeColor = new Color(255, 0, 0);
		//System.out.println("Painting Bandwidth Broker");
	
		selectColor = Color.red;
		linked = false;
		my_flash = 0;
  }

  public void paintNode(Graphics g, Node pick, FontMetrics fm, double xscale, double yscale, double xoffset, double yoffset, boolean visible) {

	String bb_info;
	int x = (int) (((double) this.x * xscale) + xoffset);
	int y = (int) (((double) this.y * yscale) + yoffset);

	bb_info = new String("");
	bb_info = new Integer(externalID).toString();
	bb_info += "," + new Integer(domain_num).toString();

    g.setColor((this == pick) ? selectColor :
			   (fixed ? fixedColor : nodeColor));
    int w;
	w = fm.stringWidth(bb_info) + 2;
	
    int h = 2 * fm.getHeight() + 2;
    int hi = fm.getHeight();
    if (!visible)
	{
		g.clearRect(x - w/2, y - h/2 , w, h);
		return;
	}
    g.fillRect(x - w/2, y - h/2 , w, h);
    g.setColor(Color.black);
    g.drawRect(x - w/2, y - h / 2, w, h);
	g.drawString("BB", x-(w-2)/2, y);
	g.drawString(bb_info, x -(w-2)/2, y + hi);
	

  }

  private void flash(Graphics g, int w, int h, int x, int y ) //int action)
  {

  }
  
  public boolean isRouter() {
	  return false;
  }

  public boolean isSender() {
    return false;
  }

  public boolean isReceiver() {
    return false;
  }

  public boolean isBRouter() {
	  return false;
  }

  public boolean okAddLink() {
    return true;
  }

	public boolean isBB() {
		return true;
	}

}
// END OF class Router








