/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef IN_PCB_H
#define IN_PCB_H

#define WILDCARD 0
#define NO_WILDCARD 1

#define sbspace(inp) ((inp)->inp_rcv_hiwat)

struct inp_buf {
  unsigned long cc;              // actual chars in buffer
  unsigned long hiwat;           // max actual char count
  unsigned char *buffer;         // buffer content
};

// data structure for blocked user data
struct pending_buf{
  unsigned long cc;              // number of bytes moved to send buffer
  unsigned long hiwat;           // length of the payload
  const unsigned char *buffer;   // payload of the blocked packet
};

struct inpcb {
  struct inpcb *inp_next, *inp_prev;  // doubly linked list of inpcb
  struct inpcb *inp_head;             // pointer back to chain of inpcb's for this protocol
  // four-tuple used to identify a connection
  ADDRESS 	inp_fid;              // foreign id #
  short 	inp_fport;            // foreign port #
  ADDRESS 	inp_lid;              // local id   #
  short 	inp_lport;            // local port #
  char 	*inp_ppcb;                    // pointer to per protocol PCB
  int 	con_id;                       // connection id #
  unsigned long inp_rcv_hiwat;        // receive buffer size
  struct inp_buf inp_snd;             // send buffer
  struct pending_buf blocked_pkt;     // data blocked to send
  int 	usrreq;                       // user request
  int 	traffic_type;                 // best effort or EF
};

// possible values of usrreq
#define NONE         0
#define OPEN         1
#define CONNECTED    2
#define CLOSE        3

#endif //_IN_PCB_H_