/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

// Contains declarations of messages

#ifndef _MESSAGES_H
#define _MESSAGES_H

#include <stdio.h>

// Containts the type of message received
// by a specific entity.
// This is used to notify the GUI

#define DATA 		11
#define FAILED 		10
#define RECOVERED 	15
#define TOPOLOGY 	14
#define TIME 		12
#define SENDER 		0
#define ROUTER 		1
#define RECEIVER 	2
#define ROUTER_BORDER 	3
#define BB 		4
#define TCP_SENDER 	5
#define TCP_RECEIVER 	6


message Upcall {
  int message_type;
  // Rest of them are defined in rsvp.h
  int entity_type;
  ename id;
  net_addr fromnode, tonode, src;
  clocktype time_now;
};

message Topology {
  int message_type;
  int entity_type;
  ename id;
  clocktype time_now;
  net_addr fromnode, tonode, src;
  unsigned int topology[MAX_REC_NUM];
};

message sim_timer {
  int duration;                         // FAST or SLOW
};

message Terminate {};

message ref_timer {};

message data_timer {};

#endif

