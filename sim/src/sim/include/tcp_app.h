#ifndef _TCP_APP_H_
#define _TCP_APP_H_

#include "API.h"
#include <unistd.h>

#define MAX_CONNECTION_PER_NODE 5
#define CLIENT_PORT             500
#define FTP_SERVER_PORT         21
#define TEL_SERVER_PORT         23

#define APP_SENDER_WAIT_TIME    (1000 * TU_MSEC)
#define SHORT_TIME		(5000 * TU_MSEC)
#define APP_DATA_UNIT           MAX_APP_DATA_UNIT
#define APP_SEND_CYCLE          (100 * TU_MSEC)
#define TOTAL_TELNET_TIME       (60 * TU_SEC)
#define MAX_APP_SEND_DATA       (1000000 * APP_DATA_UNIT)

#ifndef MIN
#define MIN(a,b) (((a)<(b))?(a):(b))
#endif

typedef struct conn_info{
  int con_id;     	      // connection id assigned by TCP
  ADDRESS local_id;           // four-tuple identifying a connection
  ADDRESS foreign_id;
  int local_port;
  int foreign_port;
  int byte_count;             // # of bytes sent or received
  int short_byte_count;       // # of bytes received in the short period
  clocktype t_short_period;   // used for calculating short time rate
  clocktype t_conn_opened;    // time when connection is established
  clocktype t_conn_closed;    // time when connection is closed
  clocktype t_first_packet;   // time when the first packet is received
  clocktype t_last_packet;    // time when the last packet is received
} ConnInfo;

#define  TELNET_SENDER   4
#define  FTP_SENDER      5    	// also defined in Sender.java

typedef struct node_tcp_sender {
  ADDRESS local_addr;       	// address of the sender
  long subscribed_rate;     	// rate subscribed to the output link
  int sender_type;          	// FTP, TELNET, etc.
  int sender_traffic;       	// EF, best effor, etc., defined in API.h
  ename tcp_entity;         	// TCP entity
  ename chanl_entity;       	// channel entity
  unsigned short seed[3];       // seed for random number generation
  int con_num;              	// number of total connections
  int max_data;		        // number of bytes sent during each conn
  int sleep;      		// time to sleep between connections (ms)
  ConnInfo con_info[MAX_CONNECTION_PER_NODE];
} NodeTcpSender;

typedef struct node_tcp_receiver {
  ADDRESS local_addr;         // address of the receiver
  ename tcp_entity;           // TCP entity
  int con_num;                // number of total connections
  ConnInfo con_info[MAX_CONNECTION_PER_NODE];
} NodeTcpReceiver;

// Timer for telnet senders to schedule the next pkt.
message app_send_timeo{
  ADDRESS node_id;          // address of the sender
  int connection_id;        // connection id assigned by TCP
};

entity TCP_Sender(ename driver, ADDRESS src_addr, ADDRESS dest_addr[MAX_REC_NUM],
int rec_num, long subscribed_rate, int sender_type, int sender_traffic,
short seed[3], int trace_level, int data, int sleep, int start, ename stat);

entity TCP_Receiver(ename driver, ADDRESS node_id, int trace_level, ename stat);

void print_con_stat(ConnInfo *con_ptr, clocktype sim_time, FILE *stat);

void init_con(ConnInfo *con_ptr);

#endif // _TCP_APP_H_
