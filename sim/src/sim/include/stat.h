/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef __STAT_H
#define __STAT_H

#define ENQUEUE 1
#define DEQUEUE -1

struct Stat_entry_t{
  int node_id;
  int sent;
  int badsent;
  int received;
  int dropped;
  int ttldropped;
  int spam;
  int queued;
} Stat_entry;

typedef struct Stat_entry StatEntry;

message number_nodes {int type; int number;};
message start_simulation{};
message end_statistics{};
message num_domains{int num;};
message report_ttldrop{int type; int node_id;};
message report_sent{int type; int node_id;};
message report_badsent{int type; int node_id;};
message report_spam{int type; int node_id;};
message report_received{int type; int node_id;};
message report_dropped{int type; int node_id;};
message IA_bandwidth_cost{int domainnum; long cost; int tree_size; int table_size;};
message RIP_bandwidth_cost{int domainnum; long cost;long store;};
message BGP_bandwidth_cost{long cost;long store;};
message queue_packet{int type; int node_id; int how;};
message print_stats{int type; int node_id;};

#endif
