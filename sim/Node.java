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

abstract class Node {
  double x;
  double y;

  double dx;
  double dy;

  boolean fixed;
  boolean linked;

  int externalID;    // This is the ID as the simulation sees it!
  int domain_num;	// Number of the domain this node belongs to
  int sender_type;
  int sender_traffic;
  int data;			// Number of bytes sent in each FTP transfer;
  int sleep; 	    // Time that FTP sndrs sleep between FTP transfers (in ms)
	int start;
  int num_of_receivers;
  
  public static int disp = -1;
  public static boolean on = true;
  public static boolean stat = false;
  
  String lbl;

  public Color fixedColor;
  Color nodeColor;
  Color selectColor;
  
  Node()
  {
	fixedColor = Color.blue;
	nodeColor = Color.red;
	selectColor = Color.pink;
	linked = false;
	fixed = stat;

  }

  public void paintNode(Graphics g, Node pick, FontMetrics fm, double xscale,
						double yscale, double xoffset, double yoffset)
  {

    int x = (int) ((double) this.x * xscale);
    int y = (int) ((double) this.y * yscale);
	
    g.setColor((this == pick) ? selectColor :
	       (fixed ? fixedColor : nodeColor));
    String str_id = new Integer(externalID).toString();

	int w = fm.stringWidth(str_id)+ 2;
    int h = fm.getHeight() + 2;
	
    g.fillRect(x - w/2, y - h / 2, w, h);
    g.setColor(Color.black);
    g.drawRect(x - w/2, y - h / 2, w-1, h-1);
    g.drawString(str_id, x - (w-2)/2, (y - (h-2)/2) + fm.getAscent());

  }

	public abstract boolean isRouter();
	public abstract boolean isSender();
	public abstract boolean isReceiver();
	public abstract boolean isBRouter();
	public abstract boolean isBB();

	public boolean okAddLink() {
		return (!linked);
	}

	public synchronized void linkAdded() {
		linked = true;
	}

  public synchronized void linkRemoved() {
    linked = false;
  }
}
// END OF class Node
