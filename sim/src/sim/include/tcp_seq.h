/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef _TCP_SEQ_H_
#define _TCP_SEQ_H_

// TCP sequence numbers are 32 bit integers operated
// on with modular arithmetic.  These macros can be
// used to compare such integers.

#define SEQ_LT(a,b)     ((int)((a)-(b)) < 0)
#define SEQ_LEQ(a,b)    ((int)((a)-(b)) <= 0)
#define SEQ_GT(a,b)     ((int)((a)-(b)) > 0)
#define SEQ_GEQ(a,b)    ((int)((a)-(b)) >= 0)

// for modulo comparisons of timestamps
#define TSTMP_LT(a,b)   ((int)((a)-(b)) < 0)
#define TSTMP_GEQ(a,b)  ((int)((a)-(b)) >= 0)

// TCP connection counts are 32 bit integers operated
// on with modular arithmetic.  These macros can be
// used to compare such integers.

#define CC_LT(a,b)  ((int)((a)-(b)) < 0)
#define CC_LEQ(a,b) ((int)((a)-(b)) <= 0)
#define CC_GT(a,b)  ((int)((a)-(b)) > 0)
#define CC_GEQ(a,b) ((int)((a)-(b)) >= 0)

// Macro to increment a CC: skip 0 which has a special meaning
#define CC_INC(c)   (++(c) == 0 ? ++(c) : (c))

// Macros to initialize tcp sequence numbers for
// send and receive from initial send and receive
// sequence numbers.

#define tcp_rcvseqinit(tp) \
    (tp)->rcv_adv = (tp)->rcv_nxt = (tp)->irs + 1

#define tcp_sendseqinit(tp) \
    (tp)->snd_una = (tp)->snd_nxt = (tp)->snd_max = (tp)->snd_up = \
	(tp)->iss

#define TCP_PAWS_IDLE   (24 * 24 * 60 * 60 * PR_SLOWHZ)
		    /* timestamp wrap-around time */


// Increment for tcp_iss each second.
// This is designed to increment at the standard 250 KB/s,
// We also increment tcp_iss by a quarter of this amount
// each time we use the value for a new connection.

#define TCP_ISSINCR (250*1024)  // increment for tcp_iss each second

#endif // _TCP_SEQ_H_