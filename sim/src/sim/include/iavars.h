/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

/************************************************************************
 * This file contains some constants and structures                     *
 * for SAVE algorithm                                                   *
 ************************************************************************/

#ifndef __IAVARS_H
#define __IAVARS_H

#include "API.h"

// Possible states for forwarding table entries
typedef enum { TODO, DONE } Entry_State;
typedef enum { HIGH, LOW } Prio_State;

// Structure for forwarding table entry
typedef struct fw_tbl_entry {
  ADDRESS destAddr;             // address of the destination node
  ADDRESS nextAddr;             // address of nexthop router
  int interface;                // interface on which to forward to reach destination node
  Entry_State state;		// state of the entry, is it handled or not
} FORWARDING_ENTRY;

// Structure for remembering interdomain links
typedef struct out_link_entry {
  ADDRESS fromNode;             // address of the origin node
  ADDRESS toNode;		// address of destination node
  int interface;                // interface to destination node
} LINK_ENTRY;

// Structure for incoming table entry
typedef struct ia_tbl_entry {
  ADDRESS nodeAddr;             // address of the origin node
  int interface;                // interface on which to expect packets from this node
  Prio_State pState;
} INCOMING_ENTRY;

// Structure for incoming tree entry
// tree is stored as a table
typedef struct ia_tree_entry {
  ADDRESS parentAddr;           // address of the parent node
  ADDRESS childAddr;            // address of the child node
  int interface;                // interface on which to expect packets from child node
} INCOMING_TREE_ENTRY;

// Structure for incoming node entry
// this is the abstraction of the information stored for
// each node in order to run FROM algorithm
typedef struct ia_node_entry {
  ADDRESS node_id;	                // id of the node
  INCOMING_TREE_ENTRY* incomingTree;	// pointer to tree structure
  INCOMING_ENTRY* incomingTable;	// pointer to incoming table
  INCOMING_ENTRY* domainTable;	        // pointer for interdomain incoming table
  INCOMING_TREE_ENTRY* domainTree;	// pointer to interdomain tree structure
  FORWARDING_ENTRY* forwardingTable;    // pointer to forwarding table
  ADDRESS* star_set;	                // pointer to the star set
  int node_count;	                // size of forwarding table
  int inc_table_size;                   // size of incoming table
  int inc_tree_size;                    // size of tree atructure
  int dom_table_size;                   // size of interdomain incoming table
  int dom_tree_size;                    // size of interdomain tree atructure
  int ftable_size;	                // size of forwarding table
  int ssize;		                // current size of star set
  clocktype updateInterval;             // possibly needed to determine the time of next update
					// if we are doing periodic updates
} INCOMING_NODE_ENTRY;

#endif
