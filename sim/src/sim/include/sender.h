/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#include "API.h"
#include <string.h>
#include <unistd.h>
#include "time.h"
#include "debug.h"

// sender modes
#define ON		1
#define OFF  		0
#define EXPO		0
#define CONSTANT 	1
#define	PARETO		2
#define FARIMA		3

//  UDP protocol header, Per RFC 768, September, 1981.

struct udphdr {
  short uh_sport;       	// source port
  short uh_dport;       	// destination port
  short uh_ulen;        	// udp length
  short uh_sum;         	// udp checksum (not used)
};

typedef struct _traffic_char {
  int sender_type;		// type of sender (defined above)
  sockaddr_in dest[MAX_REC_NUM];// receivers this node sends to
  int id[MAX_REC_NUM];	        // id of next packet to each receiver
  int cur_rec_index;		// receiver this sender currently sends to
  sockaddr_in cur_rec;		// recx this sender sends to at this point
  int sender_traffic;	 	// best effort or EF
  int rec_num;	 	        // # of receivers this sender sends to
  float peak_rate;		// rate at which packets are sent during ON periods (Bps)
  float on_period;		// avg duration of ON period (clock ticks)
  float off_period;		// avg duration of OFF period (clock ticks)
  float beta;			// shape param for ON period (Pareto)
  float	gamma;			// shape param for OFF period (Pareto)
  int packet_size;		// size of packets sent	(bytes)
  int data_interval;		// packet interarrival time (clock ticks)
  int status;			// OF/ONN
  float	on_location;		// loc parm for ON per in Pareto distrib
  float off_location;   	// loc parm for OFF per in Pareto distrib
  clocktype last_on;		// last time sender was ON (for stats)
  clocktype last_off;		// last time sender was OFF (for stats)
  clocktype on_fin;		// end of ON period (clock ticks)
  clocktype off_fin;		// end of OFF period (clock ticks)
  clocktype stop;		// time when sender should stop sending  packets
  ADDRESS next_dest;		// if ctime> 0 start sending here at ctime
  clocktype ctime;		// time at which change occurs (or 0)
} traffic_char;

extern int expo(int mean, unsigned short seed[3]);