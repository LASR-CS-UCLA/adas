/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef API_H
#define API_H

#include <sys/types.h>
#include "ip.h"
#include "time.h"
#include "Common.h"

// define some constants

#define MAX_NODE_NUMBER 200
#define MAX_FILTERS 15
#define MAX_QSIZE 60
#define MAX_PQSIZE 20
#define MAX_PARTITION_NUM 26
#define MAX_NODE_PER_ENTITY 200
#define MAX_INTERFACE_NUM 24
#define MAX_BORDER_ROUTERS 150
#define MAX_DOM_NUMBER 150
#define TTL_MAX	16
#define LINK_BW 2000000 // 2 Mbit
#define RSVP_MAX_MSGTYPE 10

#define DEFAULT_ADDRESS   9999

#ifndef TRUE
#define TRUE 1
#endif

#ifndef FALSE
#define FALSE 0
#endif

#define BEST_EFFORT 0
#define EF 1

typedef unsigned int ADDRESS;
typedef unsigned int DOM_ID;
typedef unsigned int net_addr;

struct packet {
  int pkt_len;          // Size of packet/buffer
  short pkt_offset;     // pkt_data - start_of_buff
  char pkt_flags;       // Flags
  char pkt_ttl;         // IP TTL
};


// API between DRIVER and other entities

// messages to synchronize the entities
message top_over{};
message ready{};
message start_sim{};

message nred_timer {
  int nindex;
  int lindex;
};

// message for assigning nodes to entities
message node_to_create{
  ADDRESS node_id;
  DOM_ID domain_id;
  int mask;
  int node_type;
};

// only for bgp
message bnode_to_create{
  ADDRESS node_id;
  DOM_ID  domain_id;
  int domaintype;
  int node_type;
};

//message for informing entities of local communication topology
message local_entity{
  unsigned char proto_id;
  ename entity_name;
  ADDRESS node_id;
};

// message for informing entity of global comm. topology
message remote_entity{
  ename entity_name[MAX_PARTITION_NUM];
  int partition_num;
  int node_map[MAX_NODE_NUMBER];
  int node_num;
};


#define ACCEPT 1
#define REJECT -1
#define NET         1
#define FIRST_HOP   2

message as_topology {
  char type;		  // connects to other domain or end node
  ADDRESS border_router;  // address of local router
  ename border_ename;	  // ename of border router
  DOM_ID local_domain;	  // local domain
  DOM_ID neighbor_domain; // neighbor domain
  ADDRESS neighbor_router;// ID of  neighbor router
  unsigned long bw;	  // in bps
};

message add_brouter {
  ADDRESS local_router;			// router to which the msg is sent
  int router_num;			// num of routers contained in msg
  ADDRESS brouter_id[MAX_BORDER_ROUTERS];
};

// API between TCP and other entities

// message from app to tcp.
// announce willingness to accept connections; give port number
// used by server

message app_to_tcp_listen{
  ADDRESS node_id;
  short server_port_num;
};

// Actively attempt to establish a connection
// used by client

message app_to_tcp_open{
  ADDRESS src_id;
  short src_port_num;
  ADDRESS dest_id;
  short dest_port_num;
  int traffic_type;    // best effort, EF, etc.
};

#define MAX_APP_DATA_UNIT 1024

// Send some data over the connection
message app_to_tcp_send{
  ADDRESS node_id;
  int connection_id;
  unsigned char payload[MAX_APP_DATA_UNIT];
  int length;    	// actual length of data
  ename stat;
};


// Release the connection
message app_to_tcp_close{
  ADDRESS node_id;
  int connection_id;
};

// message from tcp to app

// Report the result of app_to_tcp_listen
message tcp_to_app_listen_result{
  ADDRESS node_id;
  short server_port_num;
  int connection_id;	// -1 - listen failed, >=0 - connection id
};

// If type = ACTIVE_OPEN, report the result of app_to_tcp_opened;
// otherwise, TCP has acceptted a connect attempt, and reports it to
// the node that has issued the corresponding app_to_tcp_listen

#define ACTIVE_OPEN  1
#define PASSIVE_OPEN 2

message tcp_to_app_opened{
  int type;           // 1 - ACTIVE_OPEN, 2 - PASSIVE_OPEN
  ADDRESS l_id;
  short l_port_num;
  ADDRESS f_id;
  short f_port_num;
  int connection_id;  // -1 - open failed, >=0 - connection id
};

// Report the result of app_to_tcp_send
message tcp_to_app_data_sent{
  ADDRESS node_id;
  int connection_id;
  int length;        // length of data sent by TCP
};

// Submit data received from the connection
message tcp_to_app_data_recvd{
  ADDRESS node_id;
  int connection_id;
  unsigned char payload[MAX_APP_DATA_UNIT];
  int length;        // length of data received by TCP
};

// Report the result of app_to_tcp_close, if type = ACTIVE_CLOSE
// Otherwise, the connection is terminated because of timeout
// or other connection errors

#define ACTIVE_CLOSE  1
#define PASSIVE_CLOSE 2

message tcp_to_app_closed{
  int type;          // 1 - ACTIVE_CLOSE, 2 - PASSIVE_CLOSE
  ADDRESS node_id;
  int connection_id;
};


// API between channel and other entities

#define MAX_PKT 80

// packets from upper layer entities to channel entity
message packet_to_channel{
  ADDRESS my_id;
  ADDRESS next_hop;
  int force;
  struct ip ip_header;
  unsigned char payload[MAX_PKT];
  int size;    	              // actual size of the payload
};

// packets from channel entity to upper layer entities
message packet_from_channel{
  ADDRESS my_id;
  ADDRESS last_hop;   	  // id of last hop
  struct ip ip_header;
  unsigned char payload[MAX_PKT];
  int size;	       	  // actual size of the payload
};

// packets between channel entities
message channel_packet{
  ADDRESS sender_id;      	// sender of the packet
  ADDRESS recver_id;		// receiver of the packet
  struct ip ip_header;
  unsigned char payload[MAX_PKT];
  int size;			// actual size of the payload
};

#define END_NODE 1
#define ROUTER_NODE 2

// API between routing protocol and other entities

// unicast domain query, to determine if two nodes of a route are in the same domain
message unicast_domain_query{
  ADDRESS source;
  ADDRESS destination;
  ename entity_name;
};

// unicast domain reply
message unicast_domain_reply{
  int if_same_domain;
  int domain_id;
};

message domain_type_query{
  int domain_id;
  ename entity_name;
};

message domain_type_reply{
  int domain_type;
};


// RIP needs to inject some routes into BGP, so there should be some
// messages for interaction between them.
message rip_route{
  ADDRESS source;
  ADDRESS destination;
  ADDRESS nexthop;
  int cost;
  int interface;
};

// BGP needs to inject default route into RIP, so there should be some
//   message interaction between them.
message bgp_default_route{
  ADDRESS exit_router;
};

message invalid_default{
  ADDRESS exit_router;
};

// messages from channel to routing entity to learn the route
message incoming_route_query{
  ADDRESS source;		// source of the route
  ADDRESS destination;	        // destination of the route
  ename entity_name;	        // entity submitting the query
};

// unicast route query
message unicast_route_query{
  ADDRESS source;		// source of the route
  ADDRESS destination;	        // destination of the route
  ename entity_name;	        // entity submitting the query
};

message incoming_route{
  ADDRESS source;
  ADDRESS destination;
  ADDRESS nexthop;
  ADDRESS interface;
};

// unicast route query reply
message unicast_route{
  ADDRESS source;		// source of the route
  ADDRESS destination;	        // destination of the route
  ADDRESS nexthop;	        // nexthop address
  int cost;		        // cost of the outgoing interface
  int flags;		        // flags for this destination
  ADDRESS out_if;		// next hop for tunnel routes
  ADDRESS egress_router;	// egress router of this domain for this destination
};

// multicast route query
message multicast_route_query{
  ADDRESS my_id;		// my address
  ADDRESS source;		// source of the route
  ADDRESS destination;	        // multicast group address
  ename entity_name;	        // entity submitting the query
};

// multicast route query reply
message multicast_route{
  ADDRESS my_id;		// my address
  ADDRESS source;		// source of the route
  ADDRESS destination;	        // multicast group address
  ADDRESS out_interface[MAX_INTERFACE_NUM];	// outgoing interfaces
  int cost[MAX_INTERFACE_NUM];	// cost of each interface
  int num_interface;	        // number of outgoing interfaces
};

// group source information
message GroupSrcInfo{
  ADDRESS my_id;		// my address
  ADDRESS source;		// source address
  ADDRESS group;		// group address
};

message reroute_request {
  ADDRESS fa;
  ADDRESS ha;
};

message topology_request {
  ename entity_name;	        // entity submitting the query
};

struct rou_node {
  ADDRESS node_id;
  int numofinterfaces;
  struct link_char destinations[MAX_INTERFACE_NUM];
};

message topology_reply {
  int numofnodes;
  struct rou_node topol_nodes[MAX_NODE_PER_ENTITY];
};

message tx_timer {
  ADDRESS node_id;
  ADDRESS link_dest;
  int nindex;
  int lindex;
  int tr;
};

message egr_timer {
  int nindex;
  ADDRESS node_id;
  ADDRESS egress;
};

message node_char_msg {
  ADDRESS node_id;
  int num_of_ifaces;
  struct link_char iface_char[MAX_INTERFACE_NUM];
  int node_type;
  int domainnum;
};

message map_node_domain{
  ADDRESS node_id;
  int domain;
};
#endif // API_H
