/* $Id: eval.h,v 1.1 2001/04/04 21:58:51 sunshine Exp $
 *
 * eval.h -- header file for evaluation routines
 *
 */
#define mdist   u.I

enum Field {Len, A, B, Hops};

void twofield_sptree(Graph*, Vertex*, enum Field, enum Field);

