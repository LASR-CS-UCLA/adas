/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef _TCP_PROTO_H_
#define _TCP_PROTO_H_

#include "API.h"
#include "in_pcb.h"
#include "tcp.h"
#include "tcpip.h"
#include "tcp_sim.h"
#include "tcp_var.h"

extern int append_buf(struct inpcb *, const unsigned char *, int, ename, struct tcpstat *, int);

extern int del_buf(struct inpcb *inp, int length, ename upperlayer, struct tcpstat *tcpstat, int);

extern int get_conid(struct inpcb *);

extern void insque_ti(struct tcpiphdr *, struct tcpiphdr *);

extern int in_cksum(unsigned short *, int);

extern struct inpcb *in_pcballoc(struct inpcb *, int, int);

extern void in_pcbdetach(struct inpcb *);

extern struct inpcb *in_pcblookup(struct inpcb *, ADDRESS, short, ADDRESS, short, int);

extern struct inpcb *in_pcbsearch(struct inpcb *, int);

extern void panic(char *);

extern void remque_ti(struct tcpiphdr *);

extern struct inpcb *tcp_attach(struct inpcb *, int, short, int, short);

extern void tcp_canceltimers(struct tcpcb *);

extern struct tcpcb *tcp_close(ename, struct tcpcb *, struct tcpstat *, int);

extern void tcp_connect(TCP_NODE *, ADDRESS, short, ADDRESS, short, int,
struct tcpstat *, FILE *, ename, int trace_level, ename);

extern void tcp_disconnect(TCP_NODE *, int, struct tcpstat *, FILE *, ename,
int trace_level, ename);

extern struct tcpcb *tcp_drop(ename, ename, struct tcpcb *, unsigned long,
struct tcpstat *, FILE *, ename, int trace_level, ename);

extern void tcp_fasttimo(ename, ename, struct inpcb *, unsigned long,
struct tcpstat *, FILE *, ename, int trace_level, ename);

extern void tcp_init(TCP_NODE *, ADDRESS, DOM_ID, int);

extern void tcp_input(ename, ename, struct ip, const unsigned char *, int,
struct inpcb *, tcp_seq *, unsigned long,struct tcpstat *, FILE *, ename, int trace_level, ename);

extern void tcp_listen(TCP_NODE *, ADDRESS, short, FILE *);

extern int tcp_mssopt();

extern struct tcpcb *tcp_newtcpcb(struct inpcb *);

extern void tcp_output(ename, ename, struct tcpcb *, unsigned long,
struct tcpstat *, FILE *, ename, int trace_level, ename);

void print_tcp_win(FILE *, struct tcpcb *, char *);

extern void tcp_respond(ename, struct tcpcb *, struct tcpiphdr *,
int, tcp_seq, tcp_seq, int, struct tcpstat *, int);

extern void tcp_send(TCP_NODE *, int, const unsigned char *, int,
struct tcpstat *, FILE *, ename, int trace_level, ename);

extern void tcp_setpersist(struct tcpcb *);

extern void tcp_slowtimo(ename, ename, struct inpcb *, unsigned long *,
unsigned long *, struct tcpstat *, FILE *,ename, int trace_level, ename);

extern struct tcpiphdr * tcp_template(struct tcpcb *);

extern entity TCP(ename creator, int idnum, int trace_level, ename statistics);

#endif // _TCP_PROTO_H_
