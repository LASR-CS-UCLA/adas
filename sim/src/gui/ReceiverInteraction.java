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

class ReceiverInteraction extends Dialog implements ActionListener, 
      ItemListener
{
  CheckboxGroup group = new CheckboxGroup();
  Checkbox all[];
  Checkbox filter;

  long mcastaddr;
  int answer;
  boolean filterState;
  int howmany;
  Button done = new Button();

  public ReceiverInteraction(Graph g, Mcast m[], int nogroups, int receiverid)
  {
  	super(g, "Multicast Group");

  	setModal(true);

	GridBagLayout gr = new GridBagLayout();
	setLayout(gr);

	Graph.constrain(this, new Label("Group choice for Receiver "
									+ receiverid), 0, 0, 2, 1);

	howmany = nogroups;
	all = new Checkbox[nogroups];
	System.out.println("There are " + nogroups + " groups");
	for (int i = 0; i < howmany; i++) {
	  all[i] = new Checkbox(toIP(m[i].addr), group, false);
	  all[i].addItemListener(this);
	  Graph.constrain(this, all[i], 0, i+1, 1, 1);
	}


	filter = new Checkbox("FF/WF (default FF)", null, false);
	Graph.constrain(this, filter, 0, howmany+1, 2, 1);
	done = new Button("Done!");
	Graph.constrain(this, done, 0, howmany+2, 2, 1);
	done.addActionListener(this);
	pack();
	//setSize(100, 300);
	show();

   }

   int getAddr(boolean b[])
   {
	 b[0] = filterState;
	 return answer;
   }
 
   public void actionPerformed(ActionEvent evt)
   {
   	if (evt.getSource() instanceof Button) {
	  // HERE record the mcast group index
	  Checkbox c = group.getSelectedCheckbox();
	  if (c == null)
		answer = -1;	// by default it is unicast
	  else
		// compare againts all checkboxes
		for (int i = 0; i < howmany; i++)
		  if (c == all[i])
			answer = i;
	  System.out.println("ANSWER == " + answer);
   	}

	filterState = filter.getState();
	
   	setVisible(false);
   	dispose();
   }

   public void itemStateChanged(ItemEvent evt) {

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


