/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

/************************************************************************
 * Taken from Glomosim's BellmanFord routing  and changed a bit         *
 ************************************************************************/

#ifndef _RIP_H_
#define _RIP_H_

#include "ripvars.h"

void RoutingRIPInitRoutingTable(NODE_ENTRY *nodePtr,
ROUTING_ENTRY *routeTablePtr, int numNodes,  NODE_ENTRY * nodes);

void RoutingRIPInitForwardingTable(NODE_ENTRY *nodePtr,
ROUTING_ENTRY *rTablePtr, int numNodes, ename ia, FILE* riptrace);

RoutingRIPHeader RoutingRIPBuildHeader(ADDRESS sourceAddr,
ADDRESS destAddr, int payloadSize);

void RoutingRIPPrintBroadcastRoutingTable(NODE_ENTRY *nodePtr,
RoutingRIPBroadcastRoutingTableRow *neighRTPtr, int numOfRTEntries, FILE* riptrace);

void RoutingRIPPrintRoutingTable(NODE_ENTRY *nodePtr,
ROUTING_ENTRY *routeTablePtr, int numNodes, FILE* riptrace);

void RoutingRIPBroadcastTriggerUpdate(NODE_ENTRY *nodePtr,
ROUTING_ENTRY *routeTablePtr, int numNodes,
RoutingRIPBroadcastRoutingTableRow **brt, NODE_ENTRY * nodes, ename bgp,
FILE* riptrace, int default_router,int* size, int* number);

void RoutingRIPBroadcastRoutingTable(NODE_ENTRY *node,
ROUTING_ENTRY *routeTablePtr, int numNodes, RoutingRIPBroadcastRoutingTableRow * brt,
NODE_ENTRY * nodes, ename bgp, FILE* riptrace, int default_router, long* size, int* number);

void RoutingRIPHandleRoutingTableTO(NODE_ENTRY *nodePtr,
ROUTING_ENTRY *routeTablePtr, int numNodes);

void RoutingRIPUpdateRoutingTable(NODE_ENTRY*nodePtr,
ADDRESS neighborAddr, int numOfRTEntries, ROUTING_ENTRY *routeTablePtr,
RoutingRIPBroadcastRoutingTableRow *neighRTPtr, ename creator,
FILE* riptrace, ename ia, int node_count);

void RoutingRIPHandleRouteChange(NODE_ENTRY *nodePtr, ROUTING_ENTRY *routeTablePtr);

void RoutingRIPInitRoutingStats(NODE_ENTRY *node);

void SetUpInterfaces(NODE_ENTRY *node, ROUTING_ENTRY *routeTable, int numNodes,
NODE_ENTRY * nodes, int* num);

int find_node_index( NODE_ENTRY *ptr_table, int table_count, ADDRESS node_id );

message update_routing_table{
  int sender; 
  int target;
  RoutingRIPHeader header;
  RoutingRIPBroadcastRoutingTableRow * brt;
  int num;
  };

#define MESSAGE_LOSS_PROBABILITY 	0

#define LINK_FAILURE_PROBABILITY 	0.2

#define LINK_FAILURE_DELAY  		(1*MILLI_SECOND)

message link_failed{};

message trigger_update{int target;};

message broadcast_routing_table{
  ADDRESS target;
};

#endif // _RIP_H_

