/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef IP_H
#include <sys/types.h>
#define IP_H

// Definitions for internet protocol version 4
// Per RFC 791, September 1981.

#define	IPVERSION               4

// protocol identification
#define IPPROTO_IP              0               // dummy for IP
#define IPPROTO_ICMP            1               // control message protocol
#define IPPROTO_IGMP            2               // group mgmt protocol
#define IPPROTO_GGP             3               // gateway^2 (deprecated)
#define IPPROTO_IPIP            4               // IP encapsulation in IP
#define IPPROTO_TCP             6               // tcp
#define IPPROTO_EGP             8               // exterior gateway protocol
#define IPPROTO_PUP             12              // pup
#define IPPROTO_UDP             17              // user datagram protocol
#define IPPROTO_IDP             22              // xns idp
#define IPPROTO_TP              29              // tp-4 w/ class negotiation
#define IPPROTO_RSVP            46              // resource reservation
#define IPPROTO_INDRA		47
#define IPPROTO_EON             80              // ISO cnlp
#define IPPROTO_ENCAP           98              // encapsulation header
#define IPPROTO_DIVERT          254             // divert pseudo-protocol
#define IPPROTO_RAW             255             // raw IP packet
#define IPPROTO_MAX             256

// protocol number for simulation
#define IPPROTO_CHANNEL		0		// channel
#define IPPROTO_DVMRP		100		// distance vector multicast
#define IPPROTO_ROUTE		101		// Mobile IP packets between FA and HA
#define IPPROTO_RSVP_ROUTE	102		// reroute messages for RSVP
#define	IPPROTO_RSVP_TUN_ROUTE  103             // Add tunnel interface
#define IPPROTO_TCP_APP		104		// tcp sender and receiver
#define IPPROTO_RIP		155		// Routing Information protocol
#define IPPROTO_BGP		255
#define IPPROTO_IA		200

// Structure of an internet header, naked of options.
// We declare ip_len and ip_off to be short, rather than u_short
// pragmatically since otherwise unsigned comparisons can result
// against negative integers quite easily, and fail in subtle ways.

#define	IP_DF 0x4000		      // dont fragment flag
#define	IP_MF 0x2000		      // more fragments flag
#define	IP_OFFMASK 0x1fff	      // mask for fragmenting bits

struct ip {
  char ip_hl:4,		              // header length
       ip_v:4;			      // version
  char	ip_tos;			      // type of service
  short	ip_len;			      // total length
  short	seqnum;			      // identification
  short	ip_off;			      // fragment offset field
  char	ip_ttl;			      // time to live
  char	ip_p;			      // protocol
  short	ip_sum;			      // checksum
  int ip_src,ip_dst;		      // source and dest address
};

#define	IP_MAXPACKET 65535	      // maximum packet size
#define IPDEFTTL 16                   // default ttl
#define IPDEFTOS 0x10                 // default TOS

// Definitions for IP type of service (ip_tos)
#define	IPTOS_LOWDELAY		0x10
#define	IPTOS_THROUGHPUT	0x08
#define	IPTOS_RELIABILITY	0x04
#define	IPTOS_MINCOST		0x02

#define DS_EF 0x01                  // Codepoint for EF, 0x01<<2 actually
#define DS_BE 0x00		    // Codepoint for BE 									*/

// Definitions for IP precedence (also in ip_tos) (hopefully unused)

#define	IPTOS_PREC_NETCONTROL		0xe0
#define	IPTOS_PREC_INTERNETCONTROL	0xc0
#define	IPTOS_PREC_CRITIC_ECP		0xa0
#define	IPTOS_PREC_FLASHOVERRIDE	0x80
#define	IPTOS_PREC_FLASH		0x60
#define	IPTOS_PREC_IMMEDIATE		0x40
#define	IPTOS_PREC_PRIORITY		0x20
#define	IPTOS_PREC_ROUTINE		0x00

// Definitions for options

#define	IPOPT_COPIED(o)		((o)&0x80)
#define	IPOPT_CLASS(o)		((o)&0x60)
#define	IPOPT_NUMBER(o)		((o)&0x1f)

#define	IPOPT_CONTROL		0x00
#define	IPOPT_RESERVED1		0x20
#define	IPOPT_DEBMEAS		0x40
#define	IPOPT_RESERVED2		0x60

#define	IPOPT_EOL		0		// end of option list
#define	IPOPT_NOP		1		// no operation

#define	IPOPT_RR		7		// record packet route
#define	IPOPT_TS		68		// timestamp
#define	IPOPT_SECURITY		130		// provide s,c,h,tcc
#define	IPOPT_LSRR		131		// loose source route
#define	IPOPT_SATID		136		// satnet id
#define	IPOPT_SSRR		137		// strict source route

// Offsets to fields in options other than EOL and NOP
#define	IPOPT_OPTVAL		0		// option ID
#define	IPOPT_OLEN		1		// option length
#define IPOPT_OFFSET		2		// offset within option
#define	IPOPT_MINOFF		4		// min value of above
#define	IP_MSS		        576	        // default maximum segment size

typedef struct {
  short sin_port;
  unsigned int sin_addr;
  int mask;
} sockaddr;

typedef sockaddr sockaddr_in;

// Internet address
//  This definition contains obsolete fields for compatibility
//  with SunOS 3.x and 4.2bsd.  The presence of subnets renders
//  divisions into fixed fields misleading at best.  New code
//  should use only the s_addr field.
struct in_addr {
  union {
    struct { char s_b1, s_b2, s_b3, s_b4; } S_un_b;
    struct { short s_w1, s_w2; } S_un_w;
    unsigned long S_addr;
  } S_un;

#define s_addr  S_un.S_addr         // should be used for all code
#define s_host  S_un.S_un_b.s_b2    // OBSOLETE: host on imp
#define s_net   S_un.S_un_b.s_b1    // OBSOLETE: network
#define s_imp   S_un.S_un_w.s_w2    // OBSOLETE: imp
#define s_impno S_un.S_un_b.s_b4    // OBSOLETE: imp #
#define s_lh    S_un.S_un_b.s_b3    // OBSOLETE: logical host
};

#define IN_CLASSD(i)        	(((long)(i) & 0xf0000000) == 0xe0000000)
#define IN_MULTICAST(i)     	IN_CLASSD(i)
#define INADDR_ANY      	(unsigned long)0x00000000
#define INADDR_LOOPBACK     	(unsigned long)0x7F000001
#define INADDR_BROADCAST    	(unsigned long)0xffffffff  // must be masked


#endif // IP_H
