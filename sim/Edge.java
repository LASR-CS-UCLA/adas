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

class Edge {
	/* XXX have to be the same as the constants defined in channel.h */
	public static final int TAILDROP = 0;
	public static final int RED = 1;
	public static final int NRED = 2;
	public static final int MIN_THRES = 5;
	public static final int MAX_THRES = 15;
	public static final int QUESIZE = 20;
	public static final int PQUESIZE = 20;

	int from, to;
	int fromnode, tonode;
	int type;
	long delay, bw;
	int min_thres, max_thres; /* for RED links */
	int quesize, pquesize;
	int srcnode;
  
	final static Color default_color = Color.black;
	double len;
	Color edge_color = Color.black; 
	Color from_color = Color.gray;
	Color to_color =  Color.gray;
	boolean has_packet = false;
	int pos = 1;
	boolean has_color = false;  // variable to show if edge should be treated
			   // differently as far as coloring is concerned

	public boolean hasColor() {
		return has_color;
	}
}
// END OF class Edge
