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

import java.util.*;
import java.awt.*;
import java.awt.event.*;

class MoveReceiver extends Dialog implements ActionListener {

  TextField currentagent;
  TextField newagent;
  int currentagent_val;
  int newagent_val;
  Button done;

  public MoveReceiver(Graph g, int receiverid)
  {
  	super(g, "Handoff in progress!");

  	setModal(true);

	GridBagLayout gr = new GridBagLayout();
	setLayout(gr);

  	//setLayout(new FlowLayout());
  	currentagent = new TextField(4);
	newagent = new TextField(4);

	Graph.constrain(this, new Label("Handoff for receiver: " + receiverid), 0, 0, 2, 1);
	//	Graph.constrain(this, currentagent, 0, 1, 1, 1);
	// Graph.constrain(this, new Label("Current Agent"), 1, 1, 1, 1);
	int off = 2;
	Graph.constrain(this, newagent, 0, off, 1, 1);
	Graph.constrain(this, new Label("New Agent"), 1, off, 1, 1);

	done = new Button("Done!");
	//add(done);
	Graph.constrain(this, done, 0, off+1, 2, 1);
	done.addActionListener(this);
	pack();
	//setSize(100, 300);
	show();

   }

   void getData(int n[])
   {
	 //o[0] = currentagent_val;
	 n[0] = newagent_val;
   }
 
   public void actionPerformed(ActionEvent evt)
   {
   	if (evt.getSource() instanceof Button) {
   		try {
		  if (newagent.getText() == "")
			newagent_val = -1;
		  else
			newagent_val = (new Integer(newagent.getText())).intValue();
		  currentagent_val = (new Integer(currentagent.getText())).intValue();
   		}
   		catch (java.lang.NumberFormatException e) {
   			System.out.println("Exception in Integer parsing");
   		}
   	}
   	setVisible(false);
   	dispose();
   }
}






