/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef __RIPVARS_H
#define __RIPVARS_H

#include "API.h"

#define FILTER 			1
#define SMALL_INFO_SPACE_SIZE 	64
#define NETWORK_UNREACHABLE   	-2
#define MICRO_SECOND            ((clocktype) 1)
#define MILLI_SECOND            (1000 * MICRO_SECOND) //((clocktype) 1)
#define SECOND                  (1000 * MILLI_SECOND)
#define MINUTE                  (60 * SECOND)
#define HOUR                    (60 * MINUTE)
#define DAY                     (24 * HOUR)
#define ANY_DEST 		 0xfffffff
#define APP_DELAY           	(1 * MILLI_SECOND) //originally was microsecond

#define MAX_NODE_PER_DOMAIN	500
#define INCOMING_INTERVAL       (1 * SECOND)

struct message_str
{
  short layerType;            // Layer which will receive the message
  short protocolType;         // Protocol which will receive the message in the layer.
  short instanceId;           // Which instance to give message to (for multiple copies of a protocol or application).
  short eventType;            // Message's Event type.
  int error;                  // Does the packet contain errors?
  char* info;
  // size of buffer pointer to by "info" variable
  int infoSize;
  double smallInfoSpace[SMALL_INFO_SPACE_SIZE / sizeof(double)];
  int packetSize;
  char *packet;
  char *payLoad;
  int payLoadSize;
};

typedef enum { RECEIVING, PRUNED, GRAFTING } PRUNE_STATE;

typedef struct pn_list {
  ADDRESS addr;                 // Address of Router
  clocktype pruneseq;           // Sequence Number of Prune Timeout.
  clocktype prunetime;          // Timeout Value for Prunes.
  PRUNE_STATE state;            // State information for router
  struct pn_list *next;
} PN_LIST;

typedef struct gs_entry {
  ADDRESS group;                // Group Address
  ADDRESS source;               // Source Address
  PRUNE_STATE mystate;          // This router's prune state.
  clocktype graftseq;           // Sequence Number of Graft Message.
  clocktype grafttime;          // Timeout Value for Graft Message.
  PN_LIST *prunelist;           // List of downstream routers for source-group
  struct gs_entry *next;
} GS_ENTRY;

typedef struct rt_list {
  ADDRESS addr;
  struct rt_list *next;
} RT_LIST;

typedef struct rt_tbl_entry {
  ADDRESS destAddr;           // address of this node
  int mask;		      // mask of destination's domain
  ADDRESS next_router;        // Outgoing Router used for destination
  long delay;                 // one way prop delay to next hop
  long bw;                    // bw of this interface
  int quesize;                // max size of the best effort queue
  int pquesize;               // max size of the priority queue
  int quetype;                // link type  TAILDROP/RED
  int min_thres;              // minimum threshold for RED links
  int max_thres;              // max threshold for RED links
  DOM_ID ndomain_id;          // Domain ID that next hop belongs to
  ADDRESS previous_fa;        // Addr of Previous FA
  ADDRESS out_if;             // Outgoing interface (for tunnel routes)
  ADDRESS old_if;             // Outgoing interface (for tunnel routes)
  ADDRESS egress_router;      // Egress router of this domain for this destination
  RT_LIST *down_routers;      // down_routers list of immediate routers that
			      //depend upon us for communication with destination
  int cost;                   // cost to send message
  int flags;                  // route specific flags

  // ******rip support****
  short dist;
  clocktype lastModified;
  int routeChanged;
  // ***end rip support***

  } ROUTING_ENTRY;

struct statistic_str
{
  int numRTBroadcast;
  int numTriggerUpdate;
  int numRTUpdate;
  int numFromUdp;
};

typedef struct statistic_str Stat;

typedef struct lcl_list {
  ADDRESS group;            // Group Address
  int num_localclient;      // # of local machines subscribing
  struct lcl_list *next;
} LOCAL_LIST;

typedef struct node_struct {
  ADDRESS node_id;                // The node's address
  DOM_ID domain_id;               // Domain that this node belongs to
  int mask;			  // Mask of node's domain
  int node_type;                  // Type of this node, defined in messages.h
  ROUTING_ENTRY *rtable;          // Routing table - stored as array
  int rtsize;			  // Routing table size

  // *** rip support ***
  clocktype nextRTBroadcast;
  int triggeredUpdate;
  long seed;                      // for avoiding synchronization during rip updates
  // *** end rip support ***

  int num_interfaces;
  GS_ENTRY *ptable;               // (Group, Source) entry list  keeps prune info for each entry
  LOCAL_LIST *llist;              // Local client group membership.
} NODE_ENTRY;

typedef struct message_str Message;

// Routing table timeout.
#define ROUTING_RIP_TIMEOUT (60 * SECOND)

// RIP implementation.
#define ROUTING_RIP_INFINITY 16

// Periodic braoadcasting of routing tables at this interval.
#define ROUTING_RIP_BC_TIMER (300 * MILLI_SECOND)

// Used to avoid synchronization of routing table updates.
#define ROUTING_RIP_RANDOM_TIMER (1 * MILLI_SECOND)

// Don't broadcast route change to neighbor if routing table
// is going to be broadcasted within this value.
#define ROUTING_RIP_TRIGGER_UPDATE_TIMER (100 * MILLI_SECOND)

#define ROUTING_RIP_PKT_HEADER_SIZE 20

// Make sure this plus header is less than MAX_APP_DATA_UNIT.
#define ROUTING_RIP_MAX_BROADCAST_RT_SIZE 1000000	//it was 512

#define ROUTING_RIP_BROADCAST_RT_ENTRY_SIZE (sizeof(RoutingRIPBroadcastRoutingTableRow))

#define ROUTING_RIP_NUM_OF_BROADCAST_RT_ENTRY \
  (ROUTING_RIP_MAX_BROADCAST_RT_SIZE / ROUTING_RIP_BROADCAST_RT_ENTRY_SIZE)


// Describes one entry in routing table.
typedef struct  RoutingRIPRoutingTableRow_t
{
  ADDRESS nextHop;                  // Node id of the next hop node.
  short dist;                       // distance in number of hops
  clocktype lastModified;
  int routeChanged;
} RoutingRIPRoutingTableRow;


// Describes routing table information for all nodes.
typedef struct RoutingRIPRoutingTable_t
{
    clocktype nextRTBroadcast;              // time of next broadcast
    int triggeredUpdate;
    RoutingRIPRoutingTableRow *row; // one row per destination
} RoutingRIPRoutingTable;


// Describes one entry in routing table that is broadcasted
// for routing table updates.
typedef struct RoutingRIPBroadcastRoutingTableRow_t
{
    ADDRESS destAddr;
    ADDRESS nextHop;
    int dist;
    int padding;
} RoutingRIPBroadcastRoutingTableRow;


typedef struct RoutingRIPHeader_t
{
    ADDRESS sourceAddr;
    ADDRESS destAddr;
    int payloadSize;
} RoutingRIPHeader;

#define FILTERING_PROBABILITY 1

message add_routing_entry {
  ADDRESS ThisRouter;                     // my router address
  ROUTING_ENTRY rentry[MAX_NODE_NUMBER];  // routing table entry for Thisrouter
  int NumNodes;
};

message add_down_router {                 // add down_routers to routing table
    ADDRESS     ThisRouter;               // my router address
    ADDRESS     source;
    ADDRESS     DownRouter;
};

// for RIP update of route
message route_update{};

message start_incoming_alg{
 int id;
};

void AcceptRipUnicastRouteQuery(FILE *out, message unicast_route_query *msg,
NODE_ENTRY *ndentry, int node_count, int default_router);

void AcceptRipIncomingRouteQuery(FILE *out, message incoming_route_query *msg,
NODE_ENTRY *ndentry, int trace_level);

int find_node_index(NODE_ENTRY *ptr_table, int table_count, ADDRESS node_id );

void add_rip_entry_to_table(NODE_ENTRY *nodes, int node_count,
ADDRESS ThisRouter,ROUTING_ENTRY *rentry,int NumNodes );

message failed_link { ADDRESS fromNode; ADDRESS toNode;};

message recovered_link { ADDRESS fromNode; ADDRESS toNode;};

int find_rip_node(ROUTING_ENTRY* rtable, int table_count, ADDRESS find);

#endif // __RIPVARS_H







