/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef _TCP_SIM_H_
#define _TCP_SIM_H_

#include "API.h"
#include <unistd.h>

#define TCP_DELAY       1  // 1 time unit is 0.1 ms

typedef struct tcp_node {
  ADDRESS id;
  DOM_ID domain_id;       // Domain that this node belongs to
  int node_type;          // Type of this node, defined in messages.h
  struct inpcb head;      // head of queue of active inpcb's
  ename upperlayer;       // upper layer (APP)
  ename downlayer;        // lower layer (CHANNEL)
  unsigned long tcp_iss;  // initial sequence number
  unsigned long tcp_now;  // current time recorded in tick, 1 tick = 500 ms
  FILE *out;              // file that contains debugging info
} TCP_NODE;

// for tcp timer
#define FAST_TIMER     (200 * TU_MSEC)
#define SLOW_TIMER     (500 * TU_MSEC)

message sim_timer_expired{
  ADDRESS node_id;
  int duration;   // FAST or SLOW
};

#endif // _TCP_SIM_H_
