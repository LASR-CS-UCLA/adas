/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef	__receiver_h__
#define __receiver_h__

#include <string.h>
#include <math.h>
#include "API.h"
#include "dvmrp.h"

#define MAX_SENDERS 10
#define ALPHA 0.998002
#define ORIG_DELAY 100 * TU_MSEC // 100 msec
#define STEP 100000
#define LAG 100000

// Adaptation types
#define FIXED 0
#define ADAPT1 1
#define ADAPT2 2

// Modes for second adapatation technique
#define NORMAL 1
#define IMPULSE 2

// Time constants for second adaptation technique
#define VAR_DIFF (7.825 * TU_MSEC)
#define SPIKE_THRES (100 * TU_MSEC)

#define BETA 0.125

// External declarations
extern int rsvp_pkt_map(struct packet *);
extern int expo(int mean, unsigned short seed[3]);

struct timer_struct {
  double pl_delay;
  double pl_var;
  int first_time_sent;
  double first_playout;
  float talkspurt_start;
  float tlast_packet_received;
  long bytes_received;
  int last_pkt_size;
  int last_id;
  int mode;
  int p_del;
  int p2_del;
};

// Udp protocol header.
// Per RFC 768, September, 1981.
struct udphdr {
  short uh_sport;       // source port
  short uh_dport;       // destination port
  short uh_ulen;        // udp length
  short uh_sum;         // udp checksum
};

#endif // __receiver_h__