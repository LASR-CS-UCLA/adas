/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef _CHANNEL_H
#define _CHANNEL_H

#include <dvmrp.h>
#include <math.h>
#include <assert.h>
#include "messages.h"
#include "API.h"
#include "red.h"
#include "debug.h"

#define INIT_RATE 50000
#define ENQUE	0
#define DEQUE	1
#define RECEIVE	2
#define TAIL_DROP -1
#define RATE_DROP -2
#define RED_DROP -3
#define REDPKTSIZE 1000

typedef struct _packet {
  ADDRESS sender_id;	// sender of the packet
  ADDRESS recver_id;	// receiver of the packet
  struct ip ip_header;	// IP header
  char payload[MAX_PKT];// payload
  int size;		// actual size of the payload
} packet;

// link data structure
#define TAILDROP 0	// same as constants defined in
#define RED 1		// Edge.java
#define NRED 2
#define EF_PKT 2
#define BE_PKT 1
#define MAX_BKT_SIZE 30000 // 30K bytes size
#define ACTIVE 1
#define INACTIVE 0

typedef struct _linkqueue {
  ADDRESS dest;		// other end of point-to-point link
  DOM_ID ndom_id;	// neighbor domain through this link
  char que_type;	// RED vs TAIL-DROP
  unsigned long bw;	// Bandwidth in bps
  unsigned long delay;	// delay in ms
  char next_pkt_type;	// type of next pkt to be sent
  packet *cur_pkt;	// packet being currently transmitted
  // Token bucket params for output queue
  float cur_tbf_rate_limit;// Current output token bucket limit
  clocktype tbf_last_pkt_t;// arr. time of last pkt
  unsigned long tbf_n_tok; // no of tokens in bucket
  // Token bucket params for input queue
  float itbf_rate_limit;  // Token buket limit
  clocktype itbf_last_pkt_t;// arr. time of last pkt
  unsigned long itbf_n_tok; // no of tokens in bucket
  red_t rstats;		  // RED state variables
  int head;		  // head of best effort queue
  int tail;		  // tail of best effort queue
  int phead;		  // head of EF queue
  int ptail; 		  // tail of EF queue
  int qsize;		  // cur size of best effort queue
  int pqsize;		  // cur size of EF queue
  int qlimit;		  // upper limit for RED queues
  int isize;		  // size of input queue
  int status;		  // sending packets or idle
  int max_qsize;	  // maximum size of best effort queue
  int max_pqsize;	  // maximum size of EF queue
  double avg_intra_rate;
  double cur_rate;	  // long range traffic rate (TIME_WINDOW)
  clocktype last_update;  // last time the cur_rate value was updated
  long packet_num;
  long byte_num;
  int t_interval;	  // T parameter in TIME_WINDOW method
  clocktype avg_meas_tstamp;
  packet *buffer;	  // best effort queue
  packet *prio_buffer;	  // EF queue
  int blocked;	          // used to simulate a scheduler
  int num_of_flows;	  // count the active EF flows
  packet special_buffer;  // holds RSVP packets when link blocked
  int sbuffer_full;
} rlink;

typedef struct _egress {
  ADDRESS eaddr;	  // address of the router in neighbor domain
  int l_id;	 	  // the id of the next hop towards this egress
  char real;		  // set if this is actually border router
  int active;	 	  // traffic flows to this border router
  long packet_num;	  // number of packets since last checked
  unsigned long byte_num; // number of bytes since last checked
  unsigned long fbyte_num;// number of packets for "cur" measurement
  float cur_rate;
  float avg_intra_rate;
  int t_interval;
  clocktype avg_meas_tstamp;
  clocktype last_meas;	  // last time checked for cur_rate meas
} Egress;

// data structure for channel layer node
typedef struct channel_node{
  struct channel_node *next_node;   // next node in linked list
  ADDRESS node_id;	            // node's IP address
  DOM_ID domain_id;	            // domain this node belongs to
  int meas_type;	            // Way of doing measurement of InterDomain traffic, used only for border routers
  ename	rsvp;		            // rsvp entity for this node
  ename tcp;		            // tcp entity for this node
  int ntype;		            // node type
  int num_of_interfaces;            // num of local interfaces
  int num_of_border_routers;        // # rest of domain's brouters
  rlink	links[MAX_INTERFACE_NUM];   // local interfaces
  Egress egress[MAX_NODE_NUMBER];   // egresses
  int active_egress_num;
  int nactive_egress_num;
  Egress neighbor[MAX_INTERFACE_NUM]; // local neighbors
  int filter_num;	              // number of active filters
  message unicast_route route_cache;  // 1-route cache
  int cache_hits, cache_misses;       // route cache stats
  long nbyte_num;	              // number of bytes received
}CHANNEL_NODE;

typedef struct _iplayer_info {
  CHANNEL_NODE nodes[MAX_NODE_PER_ENTITY];
  ename	UniRouted, MultiRouted, tcp_entity;
  ename RIPlayer[MAX_DOM_NUMBER];
  ename BGPlayer;
  ename	channel[MAX_PARTITION_NUM];   // Other channel entities
  int NodeMap[MAX_NODE_NUMBER];       // between nodes and channel entities
  int node_count;
  FILE *out; 	                      // Trace file related variables
  char fname[64];
  char node_id[10];
  char user_id[20];
  int idnum;
  int success_rate;
  int meas_type;
  int max_qsize;
  int max_pqsize;
  int trace_level;
  ename creator;
} iplayer_info;

// entity declaration
entity CHANNEL(ename, int, int, int, int, ename, FILE*, int, int);

// function declarations
void process_packet(iplayer_info *ip_infop, ADDRESS my_id, ADDRESS lasthop,
struct ip iphdr, char *payload, int size, ename stat, ename creator, FILE*
chantrace, int filter_policy, int from_table_policy, int bad);

void submit_packet(iplayer_info *ip_infop, ADDRESS my_id,ADDRESS lasthop,
struct ip iphdr, char *payload, int size);

void forward_packet(iplayer_info *ip_infop, ADDRESS my_id,ADDRESS nexthop,
ADDRESS lasthop, struct ip iphdr, char *payload, int size, ename stat, ename
creator, FILE* chantrace, int filter_policy, int from_table_policy, int bad);

int retrieve_channel_node_table(CHANNEL_NODE *nodep, int node_count,ADDRESS node_id );

static int DropPacket(int success_rate);

int init_queues(struct rou_node node, iplayer_info *ip_infop);

int enqueue_packet(iplayer_info *ip_infop, ADDRESS my_id, ADDRESS dest,
struct ip iphdr, char payload[MAX_PKT],int size, int node_id, int link_id, ename stat);

int nred_enque(rlink *linkp, struct ip iphdr, int *ret_avg);

int red_addq(rlink *linkp, struct ip iphdr, int *ret_avg);

void process_reroute_packet(char *payload, int size, ADDRESS local_id, CHANNEL_NODE *nodep);

int McastAddress(ADDRESS addr);

extern long lrand48(void);

void dl_transmit_packet(iplayer_info *ip_infop, ADDRESS my_id, ADDRESS dest,
int node_id, int link_id, int tr, ename stat);

void dl_deliver_packet(iplayer_info *ip_infop,  ADDRESS my_id, ADDRESS dest,
int node_id, int link_id, int tr, ename stat);

int pow_w(struct wtab *w, int n);

int drop_early(int fp_len, int fp_probd, int count);

void nred_init(rlink *linkp, int min_thres, int max_thres, int maxq,
int node_id, int link_id);

void red_alloc(rlink *linkp, int weight, int inv_pmax, int th_min,
int th_max, int pkttime, int maxquesize);

struct wtab * wtab_alloc(int weight);

void print_packet(int action, struct ip iphdr, char *payload, int size,
int hsrc, int hdst, FILE *out);

void initialize_ip_layer(iplayer_info *ip_infop);

void run_nred_estimator(iplayer_info *ip_info, int node_id, int link_id);

int control_law(rlink *linkp, double qsize);

extern int expo(int mean, unsigned short seed[3]);

int hashf(int session_id);

int insert_node(CHANNEL_NODE *nodep, ADDRESS nid, int domid,
int ntype, iplayer_info *ip_infop);

int find_node(iplayer_info *ip_infop, int node_id);

extern int uniform_rand(int b, int t, unsigned short seed[3]);

#endif // _CHANNEL_H
