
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

class Sender extends Node {

  public static final int PARAMS = 8;
  public static final int NUM_OF_RECS = 100;
  public static final int EXPO = 0;
  public static final int CONSTANT = 1;
  public static final int PARETO = 2;
  public static final int FARIMA = 3;
  public static final int TCP_TELNET = 4;
  public static final int TCP_FTP = 5;

  public static final int BE = 0;
  public static final int EF = 1;

	public static final int FTP_DATA = 1000000;
	public static final int FTP_SLEEP_TIME = 500;

  double params[] = new double[Sender.PARAMS];
  int dest_addr[] = new int[Sender.NUM_OF_RECS];

  
  Color groupColor = Color.gray;
  Sender(int id)
  {
    fixed = stat;
    externalID = id;
    fixedColor = Color.gray;
    nodeColor = Color.gray;
    selectColor = Color.pink;
    linked = false;
  }

  public static Color getGroupColor(int cCnt) 
	{
	  System.out.println("Sender.getGroupColor called");
	  return Color.green;
	}

  
  public void paintNode(Graphics g, Node pick, FontMetrics fm, double xscale,
						double yscale, double xoffset, double yoffset)
	{
	  int w;
	  int x = (int) (((double) this.x * xscale) + xoffset);
	  int y = (int) (((double) this.y * yscale) + yoffset);
	  int hi = fm.getHeight();
	  String straffic;
	  
	  //System.out.println("Sender: "+ pick.externalID + " x:" + x + " y:" +y);

	  g.setColor(groupColor);

	  String str_id = new Integer(externalID).toString();
	  
	  straffic = new String("");

	  switch(super.sender_traffic) {
		case(Sender.BE):
			straffic+="BE,";
			break;
		case(Sender.EF):
			straffic+="EF,";
			break;
		default:
			straffic+="T?";
	  }
	  
	  switch(super.sender_type) {
	  case(Sender.EXPO):
		straffic += "E";
		break;
	  case(Sender.CONSTANT):
		straffic += "C";
		break;
	  case(Sender.PARETO):
		straffic += "P";
		break;
	  case(Sender.FARIMA):
		straffic += "f";
		break;
	  case(Sender.TCP_FTP):
		straffic += "TF";
		break;
	  case(Sender.TCP_TELNET):
		straffic +="TT";
		break;
	  default:
		straffic += "u";
	  }
	
	  str_id = "S" + str_id;
		
	  int w1 = fm.stringWidth(str_id) + 2;
	  int w2 = fm.stringWidth(straffic) + 2;
	  if (w1 > w2)
		w = w1;
	  else
		w = w2;
	  
	  int h = 2*fm.getHeight() + 2;
	  g.fillRect(x - w/2, y - h/2, w, h);
	  g.setColor(Color.black);
	  g.drawRect(x - w/2, y - h/2, w-1, h-1);

	  g.drawString(straffic, x -(w-2)/2, y);
	  g.drawString(str_id, x - (w-2)/2, y +hi);
	  
	}

  public boolean isRouter() {
    return false;
  }

  public boolean isSender() {
    return true;
  }

  public boolean isReceiver() {
    return false;
  }

  public boolean isBRouter() {
	return false;
  }

	public boolean isBB() {
		return false;
	}

}
// END OF class Sender
