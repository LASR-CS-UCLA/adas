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
import java.awt.event.*;
import java.lang.*;

class Legend extends Canvas implements Runnable {
 
 	String msgTypes[] = {"RSVP_RESV", "RSVP_PATH", "RSVP_RESV_TEAR",
	                     "RSVP_PATH_TEAR", "RSVP_PATH_ERR", "RSVP_RESV_ERR",
	                     "RSVP_CONFIRM", "RSVP_MAX_MSGTYPE"};
 	Color msgColors[] = {Color.blue, Color.green, Color.magenta,
	                     Color.orange, Color.yellow, Color.red,
	                     Color.cyan, Color.black};
 
 	GraphPanel my_panel;
 	Legend(GraphPanel p)
 	{
 		my_panel = p;
 	}

  public void run()
  {
	paint(getGraphics());
  }

 	public void paint(Graphics g) 
 	{
 		g.drawString("Message Legend", 30, 15);
 		for (int i = 0; i < msgTypes.length; i++) {
 			g.setColor(msgColors[i]);
 			g.fillOval(15, (i+1)*20+5, 10, 10);
 			g.setColor(Color.black);
 			g.drawString(msgTypes[i], 30, (i+1)*20+15);
 		}
 
 		// draw a heavy line here and start displaying the
 		// groups:
		for (int i = 0; i < 5; i++) {
		  g.drawLine(0, (msgTypes.length+1)*20+15+i, 150, 
					 (msgTypes.length+1)*20+15+i);
		}
		// System.out.println("I will write " + my_panel.nmcastgroups);
		g.drawString("Multicast Groups", 15, (msgTypes.length+2)*20+15);
 		for (int i = 0; i < my_panel.nmcastgroups; i++) {
		  g.setColor(my_panel.mcast[i].mycolor);
		  g.fillOval(15, (msgTypes.length+3+i)*20+5, 10, 10);
		  g.setColor(Color.black);
		  g.drawString(toIP(my_panel.mcast[i].addr),
					   30, (msgTypes.length+3+i)*20+15);
		}

 	}

  static String toIP(long a) {
	String s;
	s = new Integer((int)(a >> 24) & 0xff).toString();
	s += "." + new Integer((int)(a >> 16 & 0xff)).toString();
	s += "." + new Integer((int)(a >> 8  & 0xff)).toString();
	s += "." + new Integer((int)(a & 0xff)).toString();
	return s;
  }	


}
