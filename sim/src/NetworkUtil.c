/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

/************************************************************************
 * This file contains a few utility functions for network communication *
 * (with sockets)                                                       *
 ************************************************************************/

#include "NetworkUtil.h"
#include "Util.h"
#include <stdio.h>
#include <sys/errno.h>

// global variable to hold socket info
static int socketFD = 0;

/* read_data:
 *	reads exactly n characters from the socket
 *	arguments and return value as in read
 */

int read_data(int s,char *buf,int n)
{
  int bcount, br;
  bcount = 0;
  br = 0;
  while (bcount < n)
  {
    if ((br = read(s,buf,n-bcount)) > 0)
    {
      bcount += br;
      buf += br;
    }
    if (br < 0)
      return(-1);
  }

  return(bcount);
}

/* write_data:
 *	writes exactly n items to the socket
 *	arguments and return value as in write
 */

int write_data(int s,char *buf,int n)
{
  int bcount, br;

  bcount = 0;
  br = 0;
  while (bcount < n)
  {
    if ((br = write(s, buf, n-bcount)) > 0)
    {
      bcount += br;
      buf += br;
    }
    if (br < 0)
    {
      perror("write_data()");
      return(-1);
    }
  }

  return(bcount);
}


/* establish:
 *	establishes a socket to accept incoming requests
 */

int establish(int port)
{
  int s;
  struct sockaddr_in sa;
  char myname[MAXHOSTNAME + 1];
  struct hostent *hp;

  bzero(&sa, sizeof(struct sockaddr_in));
  strcpy(myname, "localhost");
  hp = gethostbyname(myname);
  if (hp == NULL)
    return (-1);

  sa.sin_family = hp->h_addrtype;
  sa.sin_port = htons((u_short)port);
  if ((s = socket(AF_INET, SOCK_STREAM, 0)) < 0)
    return (-1);

  if (bind(s, (struct sockaddr *)&sa, sizeof sa) < 0)
    return (-1);
  listen(s, BACKLOG);
  return (s);
}


/* get_connection:
 *	accept incoming requests,
 *	return a new socket that the incoming request
 *	will send and receive data
 */

int get_connection(int s)
{
  struct sockaddr_in isa;
  int t;
  int i;

  i = sizeof(isa);
  getsockname(s, (struct sockaddr *)&isa, &i);            // for accept()

  if ((t = accept(s, (struct sockaddr *)&isa,&i)) < 0)
    return(-1);
  return(t);
}


/* call_socket:
 *	sets up connection with the (known) server who is
 *	listening to the port.
 *	returns -1 on failure, 0 on success
 */

int call_socket(char *host, int port)
{
  struct sockaddr_in sa;
  struct hostent *hp;
  int a;
  short i;

  if ((hp = gethostbyname(host)) == NULL)
    return (-1);

  bzero(&sa, sizeof(sa));
  bcopy(hp->h_addr_list[0], (char *)&sa.sin_addr, hp->h_length);

  sa.sin_family = hp->h_addrtype;
  sa.sin_port = htons((u_short)port);

  if ((socketFD = socket(hp->h_addrtype, SOCK_STREAM, 0)) < 0)
    return (-1);
  if (connect(socketFD, (struct sockaddr *)&sa, sizeof sa) < 0)
    return (-1);
  return 0;
}

/*
 * ConnectToServer:
 *   function that connects to server on a specified port
 */

void ConnectToServer(int port)
{
  int s = call_socket("localhost", port);
  ASSERT(s >= 0, "Cannot connect to remote server");
}


/*
 * SendRequest:
 *   function that sends a request to the server
 */

int SendRequest(Request *req, int port)
{
  int wsize,reqsize = sizeof(Request);

  if(!socketFD)
  {
    ConnectToServer(port);
    fprintf(stderr, "Opened TCP connection FDid:%d to server\n", socketFD);
  }

  if ((wsize =write_data(socketFD, (char *)req, reqsize)) != reqsize)
  {
    fprintf(stderr, "FATAL ERROR when writing to socket\n");
    assert(1);
  }

  return socketFD;
}


/*
 * getSocketID:
 *   function that returns value of global variable socketFD
 */

int getSocketID()
{
  if(socketFD)
    return socketFD;
  else
    return -1;
}


/*
 * ReceiveReply:
 *   function that receives reply from the peer on a socket sFD
 */

int ReceiveReply(int sFD, unsigned char *reply, int replySize)
{
  int n;
  n = read_data(sFD, (unsigned char *) reply, replySize);
  if (n == -1)
  {
    fprintf(stderr, "READ_DATA FAILED\n");
    perror("ReceiveReply()");
  }
  else if (n != replySize)
  {
    fprintf(stderr, "ReceiveReply: size mismatch\n");
  }

  return 1;
}

