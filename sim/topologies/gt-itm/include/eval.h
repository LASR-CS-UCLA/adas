/* $Id: eval.h,v 1.3 2001/04/05 04:30:15 sunshine Exp $
 *
 * eval.h -- header file for evaluation routines
 *
 */
#define mdist   u.I

enum Field {Len, A, B, Hops};

void twofield_sptree(Graph*, Vertex*, enum Field, enum Field);

