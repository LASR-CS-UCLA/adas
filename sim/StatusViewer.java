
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
import java.io.*;

class StatusViewer extends Frame implements ActionListener
{
  Button close;

  StatusViewer(String filename) {
  	super(filename);
  	byte data[] = null;
  	File f = new File(filename);
  	long size = f.length();
    try {
  	RandomAccessFile in = new RandomAccessFile(f, "r");
    	long start = 0, end = 0, prev = in.getFilePointer();
    	String line = new String();

    	while (in.getFilePointer() < size) {
    		line = in.readLine();
    		if (line.lastIndexOf(">>>  Internal STATE:") != -1)
    			// found matching substring
    			start = prev;
    		else if (line.lastIndexOf("End Internal STATE:") != -1)
    			end = prev;
    		prev = in.getFilePointer();
 	}
 	// on exit from this loop, start and end must hold the boundary
 	// of the region to be printed
 	
	// do the reading byte by byte now:
	int e = (int)end;
	int s = (int)start;

	in.seek(start);
	System.out.println("end-start: "+ (end-start));
	data = new byte[(int)e-s];
  	int bytes_read = 0;

	while (bytes_read < e-s) 
		bytes_read += in.read(data, bytes_read, (e-s)-bytes_read);

    }
    catch (java.io.IOException e) {
		return;
    }

  	// TextArea textarea = new TextArea(new String(data), 10, 80);
  	// textarea.setFont(new Font("Courier", Font.PLAIN, 16));
  	TextArea textarea = new TextArea(new String(data), 10, 70);
  	textarea.setFont(new Font("Courier", Font.PLAIN, 14));
  	textarea.setEditable(false);
  	this.add("Center", textarea);

  	close = new Button("Close");
  	this.add("South", close);

	/*addMouseListener(new MouseAdapter() {
		public void mousePressed(MouseEvent evt) {
			this.mousePressed(evt);
		}
	});*/

	close.addActionListener(this);
  	this.pack();
  	this.show();
  }

  public void actionPerformed(ActionEvent evt)
  {
  	if (evt.getSource() instanceof Button) {
  		System.out.println("Close button pressed");
  		this.setVisible(false);
  		this.dispose();
  	}
  }
}
