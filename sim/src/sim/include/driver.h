/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef __GUI_DRIVER_H
#define __GUI_DRIVER_H

#include <math.h>
#include "debug.h"
#include "API.h"

#define FF_RECEIVER 0
#define WF_RECEIVER 1
#define FF 0
#define WF 1
#define GUI_TIMER_INTERVAL 10000

typedef struct _adj_entry {
  int type;
  long bw;
  long delay;
  int quesize;
  int pquesize;
  int domain;
  int quetype;
  int min_thres;
  int max_thres;
  int address;
  int mask;
} adj_entry;

entity UDP_Sender(ename driver, sockaddr_in dest[MAX_REC_NUM], int 
rec_num, sockaddr_in src, double tspec_parms[NUM_OF_TPARMS],int 
sender_type, int sender_traffic, int trace_level, int start, int sleep, 
ename stat, int bad_traffic, int bad_mean);

entity UDP_Receiver(ename driver, net_addr myaddr, sockaddr_in dest,
int receiver_type, int adapt_type, int trace_level, ename stat);

extern entity TCP_Sender(ename driver, ADDRESS src_addr, ADDRESS dest_addr[MAX_REC_NUM],
int rec_num, long subscribed_rate, int sender_type, int sender_traffic, short seed[3],
int trace_level, int data, int sleep, int start, ename stat);

extern entity TCP_Receiver(ename driver, ADDRESS node_id, int tracel_level, ename stat);

extern entity TCP(ename creator, int idnum, int trace_level, ename statistics);

extern entity DVMRP(ename creator, int idnum, int trace_level, ename stat);

extern entity CHANNEL(ename creator, int idnum, int SuccessRate, int egress_type,
int trace_level, ename stat,FILE* chantrace, int filter_policy, int from_table_policy);

extern entity Statistics(ename driver);

entity driver(int, char**);

extern void initialize_routing_table(adj_entry AdjacencyMatrix[MAX_NODE_NUMBER][MAX_NODE_NUMBER],
int NumNodes, ename dvmrp[MAX_PARTITION_NUM], int NumPartition,  int trace_level,
ename rip[], int domains, int* DomainMap
);

entity RIP(ename creator, int idnum, int trace_level, ename stat);

#endif
