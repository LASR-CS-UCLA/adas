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

class Receiver extends Node {

  public static final int TCP = 1;
  public static final int UDP = 0;
	
  int groupindex;
  int rec_type; 
  int homeagent = -1;
  boolean homeagent_undefined = true;
	// initially the homeagent is undefined; it will be set once
	// by addEdge and then never reset again
  boolean filter = false;		// default: false = FF

  Color groupColor = Color.gray;

  Receiver(int id)
  {
    fixed = stat;
    externalID = id;
    fixedColor = Color.gray;
    nodeColor = Color.gray;
    selectColor = Color.pink;
    linked = false;
  }


  public boolean okAddLink() {
    return true;
  }

  public void paintNode(Graphics g, Node pick, FontMetrics fm, double xscale,
						double yscale, double xoffset, double yoffset) {

	int x = (int) (((double) this.x * xscale) + xoffset);
	int y = (int) (((double) this.y * yscale) + yoffset);
		
	g.setColor(groupColor);
    String str_id = new Integer(externalID).toString();
	str_id = "R" + str_id;
    int w = fm.stringWidth(str_id) + 2;
    int h = w;

    g.fillOval(x - w/2, y - w/2, w, w);
    g.setColor(Color.black);
    g.drawOval(x - w/2, y - w/2, w, w);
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
