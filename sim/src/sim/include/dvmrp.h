/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef DVMRP_H
#define DVMRP_H

#include <unistd.h>
#include "time.h"
#include "Common.h"
#include "debug.h"
#include "ripvars.h"

#define	RS -2
#define B -1
#define EMPTY -3

#define ENTRY_SIZE  20	  // size of largest string at each position of the entry topology file
#define	DEFAULT_GRAFT_TIME	5*TU_SEC	// 5 seconds
#define	DEFAULT_PRUNE_TIME	7200*TU_SEC	// 2 hours

typedef enum { Prune, Graft, GraftAck, Data, ReRoute } MessageType;

#define PURGE 10
message ReRouteMsg {
  ADDRESS ha;
  ADDRESS fa;
  ADDRESS mh;
  int code;
};

message PruneMsg {
  ADDRESS source;	        // source router
  ADDRESS dest;		        // destination router

  // The (group, source) entry to be pruned.
  ADDRESS group;		// group address
  ADDRESS srcprune;	        // source to be pruned
  clocktype timeval;	        // timeout value for prune
};

message GraftMsg {
    ADDRESS source;		// source router
    ADDRESS dest;		// destination router
    // The (group, source) entry to be grafted.
    ADDRESS group;		// group address
    ADDRESS srcgraft;	        // source to be grafted
};

message GraftAckMsg {
  ADDRESS source;		// source router
  ADDRESS dest;		        // destination router
  // The (group, source) entry to be grafted.
  ADDRESS group;                // group address
  ADDRESS  srcgraft;	        // source to be grafted
};

message JoinMsg {
  ADDRESS group;		// Group Address
  ADDRESS my_addr;	        // Receiver Address
};

message LeaveMsg {
  ADDRESS group;		// Group Address
  ADDRESS my_addr;	        // Receiver Address.
};

message PruneTimeout {
  ADDRESS group;		// Group Address
  ADDRESS srcprune;      	// Source Router
  ADDRESS dest;		        // Destination of this message
  ADDRESS downrouter;    	// Downstream Router to be timed out
  clocktype seqnum;		// Sequence Number of this Message
};

message GraftTimeout {
  // The (group, source) entry to be grafted
  ADDRESS	group;		// Group Address
  ADDRESS	srcgraft;	// Source Router
  ADDRESS	dest;		// Destination of this message
  clocktype	seqnum;		// Sequence Number of this Message
};

#ifdef TUNNEL
#define ROUTE_TUNNEL 1
#endif
#define ROUTE_EXPIRED 2

enum { SUCCESS, FAILURE };

void AcceptUnicastRouteQuery(FILE *out, message unicast_route_query *msg,
NODE_ENTRY *ndentry, int trace_level);

ADDRESS GetNextHopRouter(ADDRESS dest, NODE_ENTRY *ndentry);

int GetNextHopCost(ADDRESS dest, NODE_ENTRY *ndentry);

void add_downrouter_to_table(NODE_ENTRY *nodes,int node_count, ADDRESS ThisRouter,
ADDRESS source,ADDRESS DownRouter );

int retrieve_dvmrp_node_table(NODE_ENTRY *ptr_table, int table_count, ADDRESS node_id );

void create_topology_reply(ename requester, NODE_ENTRY *nodep,
int local_nodes, int numofnodes);

int IsDependentRouter(ADDRESS source, ADDRESS downrouter, NODE_ENTRY *ndentry);

PN_LIST *FindPnList(ADDRESS downrouter, PN_LIST *initlist);


void add_rentry_to_table(NODE_ENTRY *nodes, int node_count,
ADDRESS ThisRouter,ROUTING_ENTRY *rentry,int NumNodes );

#endif /* DVMRP_H */
