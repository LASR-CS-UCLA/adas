import java.awt.*;

class Receiver extends Node {

  public static final int TCP = 1;
  public static final int UDP = 0;
  Font myFont;	
  int groupindex;
  int rec_type; 
  int homeagent = -1;
  boolean homeagent_undefined = true;
	// initially the homeagent is undefined; it will be set once
	// by addEdge and then never reset again
  boolean filter = false;		// default: false = FF

  Color groupColor = Color.gray;

  Receiver(int id, int dom)
  {
    fixed = stat;
    externalID = id;
    fixedColor = Color.gray;
    nodeColor = Color.gray;
    selectColor = Color.pink;
    linked = false;
    myFont=new Font("Arial",Font.BOLD,8);
    domain_num=dom;
  }


  public boolean okAddLink() {
    return true;
  }

  public void paintNode(Graphics g, Node pick, FontMetrics fm, double xscale,
						double yscale, double xoffset, double yoffset, boolean visible) {

	int x = (int) (((double) this.x * xscale) + xoffset);
	int y = (int) (((double) this.y * yscale) + yoffset);
		
	g.setColor(groupColor);
    String str_id = new Integer(externalID).toString();
	str_id = "R" + str_id;
    String dom_id = new Integer(domain_num).toString();
	str_id=str_id+(","+dom_id);
    int w = fm.stringWidth(str_id) + 2;
    int h = w;

    if (!visible)
        {
                g.clearRect(x - w/2, y - h/2 , w, h);
                return;
        }

    g.fillOval(x - w/2, y - w/2, w, w);
    g.setColor(Color.black);
    g.drawOval(x - w/2, y - w/2, w, w);
    g.setFont(myFont);
    g.drawString(str_id, x - (w-2)/2, y + w/4);
  }

  public boolean isRouter() {
    return false;
  }

  public boolean isSender() {
    return false;
  }

  public boolean isReceiver() {
    return true;
  }

  public boolean isBRouter() {
	return false;
  }

	public boolean isBB() {
		return false;
	}

}
// END OF class Receiver
