/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef _BGP_H_
#define _BGP_H_
#include "dvmrp.h"
#include "API.h"

#define MAX_HOLD_TIME         (clocktype)40000
#define MAX_KEEPALIVE_TIME    (clocktype)10000
#define MAX_RANDOM_TIME       (clocktype)5
#define DEFAULT_VERSION       4
#define START_SIGNAL_DELAY    (clocktype)500
#define CONNECT_RETRY_TIMER   (clocktype)50

#define IBGP 1
#define IGP  2
#define EBGP 3

#define Transit 1
#define Stub    2

/* some macro for IP prefix matching */
#define EXACT_MATCH 1
#define SUPER_MATCH 2
#define SUB_MATCH   3

typedef struct fail_struct{
  int failA, failB;
  int failtime;
  int failed;
}fail_struct;

// BGP message Definition
typedef enum {Open, Update, KeepAlive, Notification } BGP_MessageType;

// CONNECT Message format
message CONNECT{
 ADDRESS peerAddr;
 ADDRESS nodeAddr;
};

message ConnectTimerExpired{
 ADDRESS nodeAddr;
 ADDRESS peerAddr;
};

// OPEN Message format
message OPEN{
  ADDRESS target;          // IP address of the target

  char Version;         /* Indicates the protocol version number of the
	                         message. The current version is 4. */
  short AS_number;      /* Indicates the OPEN message sender's AS number.
													 Here is the domain id */
  clocktype Holdtime;   /* Upon receipt of an OPEN message, A BGP
													 speaker must take the smaller of its
													 configured Hold Time and received Hold Time,
													 and this smaller indicates the maximum
													 number of seconds that may elapse between
													 the receipt of successive KEEPALIVE and
													 UPDATE messages.
													 Hold Time must be 0 or at least 3 seconds. */
  ADDRESS BGP_id;          /* The BGP identifier of the sender which is
													 determined on startup. It's an IP address
													 assigned to that BGP speaker.*/
  char Opt_para_Length; /* Optional parameters' length. I think
													 in simulation we can assume it is 0,
													 which means no optional parameter. */
};

/* Update Message format*/

typedef struct IP_prefix{
  char Length;          /* The length in bits of the IP address prefix.
													 Zero means a prefix that matches all IP addresses
												*/
  ADDRESS Prefix;         /* IP address prefix followed by enough trailing
													bits to make the end of the field fall on an
													octet boundary. */
}IP_prefix;


typedef struct AS_PATH_SEGMENT{
  char seg_length;
  int *seg_value;
}AS_SEGMENT;

message UPDATE{
  ADDRESS source, target;

  short Withdrawn_Length;     /* Total length of the following
																 withdrawn routes field in the number of routes.
															*/
  IP_prefix * Withdrawn_routes;   /* A list of typed IP_prefix for the
																		 routers withdrawn from service.
																	*/
  // Attributes
  int  Origin;                //-1 means no feasible route
  AS_SEGMENT  As_path;
  ADDRESS        Next_hop;

  int         hopCount;

  IP_prefix   NLRI;           /* Network Layer Reachability Information,
																 a list of typed IP_prefix, decribing the dests
																 of the advertised path */
};

/* Attributes description: */
/* type code 1: ORIGIN: define the origin of the path information,
	value 0: IGP - NLRI is interior to the originating AS
	      1: EGP - NLRI learned via EGP
	      2: INCOMPLETE - NLRI learned by some other means
*/
/* type code 2: AS_PATH: identify the AS through which routing
   information carried in this UPDATE message has passed. It is omcposed
   of a sequence of AS path segments, each of which it a triple:
   < path segment type, path segment length, path segment value>
   path segment type:
	 1: AS_SET: unorder set of AS numbers a router in the UPDATE
		    has traversed
	 2: AS_SEQUENCE: ordered set
   path segment length: 1 octet, the number of ASs in the path segment
			value
   path segmemt value:  variable, one or more AS number eahc of which
			encoded as 2-octets field

   When a given BGP speaker advertises the route to a BGP speaker
   located in its own AS, doesn't modify AS_PATH;
   When  a given BGP speaker advertises the route to a BGP speaker
   located in other AS, modify AS_PATH as following:
   If AS_PATH is AS_SEQUENCE, the BGP speaker prepend its own AS number
   as the last element of the sequence;
   If AS_PATH is AS_SET, the BGP speaker prepend a new path segment of
   type AS_SEQUENCE to the AS_PATH, its own AS number as the value of
   the new segment.
*/

/* type code 3: NEXT_HOP: define the IP address of the border router
   that should be used as the next hop to the destinations listed in
   the UPDATE message. */

/* type code 4: MULTI_EXIT_DISC: discriminate among multiple exit or
   entry points to the same neighbouring AS. The value of the NULTI_
   EXIT_DISC is a four octets called metric. If all other factors being
   equal, the exit ot entry point with lower metric shoudl be prefered.
*/

/* type code 5: LOCAL_PREF: used by a BGP speaker to inform other BGP
   speakers in its own AS of the originating speaker's degree of
   preference for an advertised route. A BGP speaker should use the
   degree of preferrence leanred via LOCAL_PREF in its decision
   process. Four octets.*/

/* type code 6: ATOMIC_AGGREGATE:
   I think thsi attribute can be ignored when simulation. */

/* type code 7: AGGREGATOR: the BGP speaker's AS number and IP address
   who performs aggregation. Also can be ignored.*/

/* KEEPALIVE Message format */
message KEEPALIVE{
  ADDRESS source, target;
};

/* NOTIFICATION Message format */
message NOTIFICATION{
  ADDRESS source, target;

  char Errcode;     // the type of NOTIFICATION:
		    // 1: Message Header Error; 2: OPEN Message Error
		    // 3: UPDATE Message Error; 4: Hold Timer expired
		    // 5: Finite State Machine Error; 6: Cease

  char   Subcode;   // more specific information about reported error.
		    // Depends on Err_code.
  char * Data;      // Diagnose the reason for the NOTIFICATION.
		    // The content depends on Errcode and Subcode
};

/* BGP event definitions */
message Start{};
message HoldTimeOut{ADDRESS target, peer;};
message KeepAliveTimeOut{ADDRESS target, peer;};

/* BGP topology message definitions */
message add_neighbor{
  ADDRESS thisnode;   //the IP address of the modified node
  ADDRESS neighbor;   //the IP address of neightbor
};

// BGP state definition
typedef enum {Idle=1, Connection, Active, Opensent, Openconfirm, Established}BGP_state;

// BGP RIB entry definition
typedef struct RIB_entry{
  ADDRESS peer;       //from which peer receive such route

  //attributes
  char  Origin;
  AS_SEGMENT  As_path;
  ADDRESS        Next_hop;

  IP_prefix   NLRI;   // Network Layer Reachability Information,

  int removed;        //tag if the route has been removed, 0 or 1 or 2
  int hopCount;
  int interface;
  struct RIB_entry * next;
}RIB_entry;

/* peer struct */
typedef struct Peer{
  ADDRESS peer;

  int ConnectionType;
  int numroutes;
  BGP_state state;
  clocktype HoldtimeOut; //to determine if the hold timer is out
  RIB_entry * Adj_In;
  int hops;
}Peer;

// BGP nodes structure
typedef struct BGP_node_struct{
  ADDRESS    BGP_id;
  int     mask;
  DOM_ID  domain_id;
  int domain_type;

  char   Version;       /* Indicates the protocol version number of the
													 message. The current version is 4.*/
  short  As_number;     /* Indicate the OPEN message sender's AS number.
													 The same as domain id.*/
  clocktype  HoldTimer; /* Upon receipt of an OPEN message, A BGP
													 speaker must take the smaller of its
													 configured Hold Time and received Hold Time,
													 and this smaller indicates the maximum
													 number of seconds that may elapse between
													 the receipt of successive KEEPALIVE and
													 UPDATE messages.
													 Hold Time must be 0 or at least 3 seconds.*/
  clocktype KeepAliveTimer;

  RIB_entry * Local;     //RIB

  Peer   plist[MAX_BORDER_ROUTERS]; //keep track of BGP peers
  int    peer_count;                //number of peers

  int    local_pref;                /* 1 means preferred exit point in that stub domain,
																			 0 means not. */
  int    ints;
}BGP_node_entry;

/* the following message is specially for IA */
message withdrawn_route{
  ADDRESS         fromAddr;
  ADDRESS         toAddr;
  ADDRESS         nexthop;
};

entity BGP(ename creator, int trace_level, ename stat);

int  RoutingBGPFindNode(BGP_node_entry * bnodes, int node_count, ADDRESS bgp_id);

void RoutingBGPBroadcastExternalOpen(ename receiver, BGP_node_entry * bnode);

void RoutingBGPSendOpenMessage(ename receiver, BGP_node_entry * source, ADDRESS target);

void RoutingBGPSendConnectMessage(ename receiver, BGP_node_entry * source, ADDRESS target);

void RoutingBGPSendKeepAliveMessage(ename receiver, ADDRESS source, ADDRESS target);

void RoutingBGPSendNotificationMessage(ename receiver, int Errcode, int subcode,
																			 ADDRESS source, ADDRESS target);

void RoutingBGPInternalSendUpdate(ename receiver, BGP_node_entry * bnode);

void RoutingBGPExternalSendUpdate(ename receiver, BGP_node_entry * bnode);

void RoutingBGPInternalSendInitialUpdate(ename receiver, BGP_node_entry * bnode,
																				 ADDRESS source, ADDRESS target);

void RoutingBGPExternalSendInitialUpdate(ename receiver, BGP_node_entry * bnode,
																				 ADDRESS source, ADDRESS target);

void RoutingBGPSendWithdrawnUpdate(ename receiver, BGP_node_entry * bnode);

int RoutingBGPCheckOpenMessage(ename receiver, message OPEN open);

int RoutingBGPCheckUpdateMessage(ename receiver, message UPDATE update);

void RoutingBGPCopyRoute(RIB_entry * dest, RIB_entry * src);

int  RoutingBGPCheckASnumber(BGP_node_entry * bnode, AS_SEGMENT as_path);

void RoutingBGPHandleWithdrawnUpdate(ename receiver, BGP_node_entry * bnode,
																		 message UPDATE update, ename ia, int* link_id,  BGP_node_entry* nodes,
																		 int node_count, ename rip);

void RoutingBGPHandleExternalUpdateMessage(ename receiver, BGP_node_entry * bnode,
																					 message UPDATE update, ename ia, int* link_id,  
																					 BGP_node_entry* nodes, int node_count, ename rip);

void RoutingBGPHandleInternalUpdateMessage(ename receiver, BGP_node_entry * bnode,
																					 message UPDATE update, ename ia, int* link_id,  
																					 BGP_node_entry* nodes, int node_count, ename rip);

void RoutingBGPDecisionProcess(ename receiver, BGP_node_entry * bnode, ename ia,
															 int* link_id,  BGP_node_entry* nodes, int node_count, ename rip);

void RoutingBGPSelectRoutes(BGP_node_entry * bnode, ename ia, int* link_id,
														BGP_node_entry* nodes, int node_count, ename rip);

RIB_entry * RoutingBGPFindDestInLoc(BGP_node_entry * bnode, ADDRESS dest);
RIB_entry * RoutingBGPFindPrefixInLoc(BGP_node_entry * bnode, IP_prefix prefix, int mode);

void RoutingBGPAddRouteToLoc(BGP_node_entry * bnode, RIB_entry * rib, ename ia, int* link_id);

int FindBGPPeer(BGP_node_entry * bnode, ADDRESS peer);

void AddBGPPeer(BGP_node_entry * bnode, ADDRESS peer, int ConnectionType);

void RemoveBGPPeer(ename receiver, BGP_node_entry * bnode, ADDRESS peer,
									 ename rip, ename ia, int* link_id, BGP_node_entry* nodes, 
									 int node_count, FILE * out);

int minBGPPeer(BGP_node_entry * bnode);

ADDRESS ChangeDefaultRouter(BGP_node_entry * bnode, int node_count, int domain_id, FILE* out,
														ename ia, ename rip);

void RoutingBGPPrintRIBs(FILE* out, BGP_node_entry * bnode);

/* some functions for IP address operation */
void GetDotFormatFromLong(ADDRESS ip_addr, unsigned char * dotFormat);
void printIP(FILE * out, ADDRESS ipaddr);
void IPAggregation(RIB_entry * rib);
void IPDeAggregation(RIB_entry * rib, ADDRESS prefix, int mask);

#endif // _BGP_H_








