/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

/************************************************************************
 * This file contains some constants and function prototypes            *
 * for SAVE algorithm                                                   *
 ************************************************************************/

#ifndef _IA_H_
#define _IA_H_

#include "ripvars.h"
#include "iavars.h"
#include <stdio.h>

#define MICRO_SECOND            ((clocktype) 1)
#define MILLI_SECOND            (1000 * MICRO_SECOND) //((clocktype) 1)
#define SECOND                  (1000 * MILLI_SECOND)

// The maximum length of FROM message
#define MAX_MESSAGE_SIZE 10

// Propagation delay between two nodes
#define FROM_DELAY 10*MILLI_SECOND;

// Interval for periodic resend fo FROM messages if necessary
#define FROM_INTERVAL 300*MILLI_SECOND;

// Entity that runs FROM algorithm
entity IA(ename creator, int idnum, int trace_level, ename stat, int num_nodes);

// Function to initialize FROM table and tree
void InitializeIncomingTable(INCOMING_NODE_ENTRY* node, int node_count);

// Function to initialize Forwarding table
void InitializeForwardingTable(INCOMING_NODE_ENTRY* node, int node_count);

// Function that returns index of the node given its id - find
int find_inc_node(INCOMING_NODE_ENTRY *nodes, ADDRESS find, int node_count);

// Function that returns index of the node in other node's forwarding table, given its id - find
int find_node_in_f_table(INCOMING_NODE_ENTRY* node, ADDRESS find);

// Function that returns index of the node in other node's incoming table, given its id - find
int find_node_in_inc_table(INCOMING_NODE_ENTRY* node, ADDRESS find);

// Function that returns index of the node as child node
// in other node's incoming tree, given its id - find
int find_child_node_in_tree(INCOMING_NODE_ENTRY* node, ADDRESS find);

// Function to determine what is teh ID of the node on the other side of interface - find
int find_next_hop_from_int(INCOMING_NODE_ENTRY* node, ADDRESS find, FILE* iatrace);

// Function that prints incoming table of a node
void PrintIncomingTable(INCOMING_NODE_ENTRY *node,
INCOMING_ENTRY *iTablePtr, FILE* iatrace);

// Function that prints incoming tree of a node
void PrintIncomingTree(INCOMING_NODE_ENTRY *node,
INCOMING_TREE_ENTRY *iTablePtr, FILE* iatrace);

// Function that prints forwarding table of a node
void PrintForwardingTable(INCOMING_NODE_ENTRY *nodePtr,
FORWARDING_ENTRY *routeTablePtr, int numNodes, FILE *iatrace);

// Function to relink all children of the node - parent to the same interface as the parent node
void AdjustTreeAndTable(INCOMING_NODE_ENTRY* node, ADDRESS parent, int interface, FILE* iatrace);

//FROM message
message incoming_message
{
  ADDRESS destAddr; 	// Final destination of the message
  ADDRESS* from;	// Array of senders of the message
  int numfrom;		// Length of the senders array
  ADDRESS* starSet;	// Array of senders in the starSet
  int numstar;		// Length of starSet array
  int aggregatable;	// Aggregatable flag
  ADDRESS recepient;	// Current recipient of the message
  ADDRESS lastsender;	// Current sender of the message
  Prio_State priority;
};

// Message sent from routing protocol to update Forwarding table
message routing_message
{
  ADDRESS destAddr;		// Destination
  ADDRESS nextAddr;		// Next hop to destination
  int interface;		// Interface on which to forward
  ADDRESS nodeAddr;		// ID of the recepient of the message
};

//message to learn interdomain interface numbers
message link_add
{
  ADDRESS fromNode;
  ADDRESS toNode;
  int interface;
};
#endif // _IA_H_

