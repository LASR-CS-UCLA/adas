/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

/************************************************************************
 * This files borrows the interface generated                           *
 * from javah -jni ParsecSimulation and builds the rest                 *
 ************************************************************************/

#include <stdio.h>
#include "ParsecSimulation.h"
#include "Common.h"
#include "Util.h"
#include <math.h>
#include <string.h>

int GetJavaHandles(JNIEnv *, jobject);
void PassSimDataToJava(Request, JNIEnv*);
void printIPAddress(long na, char*);

static int gPort;
static int incomingPort;
static int incomingSocket;
static JNIEnv *gJavaEnv = NULL;
static jclass gJavaClass = 0;
static jobject gJavaObj, gobj;
static jmethodID gJavaCallbackMethodID;
static jstring string1;
static int first_time = 1;

/*
 * Class:     ParsecSimulation
 * Method:    NativeInitialize
 * Signature: (I[Ljava/lang/String;)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeInitialize
(JNIEnv *env, jobject obj, jint serverPort, jobjectArray array)
{
  gPort = (int) serverPort;
}


/*
 * Class:     ParsecSimulation
 * Method:    NativeAddSender
 * Signature: (IDDDDDDDDIJ)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddSender
(JNIEnv *env, jobject obj, jint domain, jdouble t0, jdouble t1, jdouble t2, jdouble t3,
jdouble t4, jdouble t5, jdouble t6, jdouble t7, jint stype, jint straffic, jint start, jint stop, jlong address)
{
  Request r;
  int s;
  char IPA[17];
  r.type = ADD_SENDER;
  r.domain = domain;
  r.tspecs[0] = (double) t0;
  r.tspecs[1] = (double) t1;
  r.tspecs[2] = (double) t2;
  r.tspecs[3] = (double) t3;
  r.tspecs[4] = (double) t4;
  r.tspecs[5] = (double) t5;
  r.tspecs[6] = (double) t6;
  r.tspecs[7] = (double) t7;
  r.sender_type = stype;
  r.sender_traffic = straffic;
  r.start = start;
  r.sleep = stop;
  r.address = address;
  //printf("PC.c sender address %u\n",address);
  s = SendRequest(&r, gPort);
  ReceiveReply(s, (char *)&r, sizeof(Reply));
  return r.which;
}

/*
 * Class:     ParsecSimulation
 * Method:    NativeAddTCPSender
 * Signature: (IIIIIDIIIII)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddTCPSender
(JNIEnv *env, jobject obj, jint domain, jint dest0, jint dest1,
jint dest2, jint dest3, jint dest4, jdouble srate, jint rec_num,
jint stype, jint straffic, jint data, jint sleep, jint start)
{
  Request r;
  int s;

  r.type = ADD_TCP_SENDER;
  r.domain = domain;
  r.rec_num = rec_num;
  r.dest[0] = dest0;
  r.dest[1] = dest1;
  r.dest[2] = dest2;
  r.dest[3] = dest3;
  r.dest[4] = dest4;
  r.tspecs[0] = (double) srate;
  r.sender_type = stype;
  r.sender_traffic = straffic;
  r.data = data;
  r.sleep = sleep;
  r.start = start;

  s = SendRequest(&r, gPort);
  ReceiveReply(s, (char *)&r, sizeof(Reply));

  return r.which;
}

/*
 * Class:     ParsecSimulation
 * Method:    NativeAddTCPReceiver
 * Signature: ()I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddTCPReceiver
(JNIEnv *env, jobject obj, jint domain)
{
  Request r;
  int s;

  r.type = ADD_TCP_RECEIVER;
  r.domain = domain;
  s = SendRequest(&r, gPort);
  ReceiveReply(s, (char *)&r, sizeof(Reply));
  return r.which;
}

/*
 * Class:     ParsecSimulation
 * Method:    NativeRemoveSender
 * Signature: (I)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeRemoveSender
(JNIEnv *env, jobject obj, jint which)
{
  Request r;
  int s;

  r.type = REMOVE_SENDER;
  r.which = (int)which;

  s = SendRequest(&r, gPort);

  return 1;
}


/*
 * Class:     ParsecSimulation
 * Method:    NativeAddReceiver
 * Signature: (IJI)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddReceiver
(JNIEnv *env, jobject obj, jint domain, jlong addr, jint filter, jlong address)
{
  Request r;
  int s;
  char IPA[17];
  r.type = ADD_RECEIVER;
  r.which = (int)addr;
  r.tspecs[0] = (float)filter;
  r.domain = domain;
  r.address = address;
  //printf("PC.c receiver address %d\n",address);
  s = SendRequest(&r, gPort);
  ReceiveReply(s, (char *)&r, sizeof(Reply));
  return r.which;
}

/*
 * Class:     ParsecSimulation
 * Method:    NativeAddDomain
 * Signature: (JI)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddDomain
(JNIEnv *env, jobject obj, jlong address, jint mask)
{
  Request r;
  int s;
  char IPA[17];
  r.type = ADD_DOMAIN;
  r.which = address;
  r.address = address;
  r.mask = mask;
  s = SendRequest(&r, gPort);
  ReceiveReply(s, (char *)&r, sizeof(Reply));
  return r.which;
}

/*
 * Class:     ParsecSimulation
 * Method:    NativeAddBind
 * Signature: (JJ)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddBind
(JNIEnv *env, jobject obj, jlong sender, jlong receiver)
{
  Request r;
  int s;
  char IPS[17],IPD[17];
  r.type = ADD_BIND;
  r.source = sender;
  r.address = receiver;
  s = SendRequest(&r, gPort);
  ReceiveReply(s, (char *)&r, sizeof(Reply));
  return r.which;
}


/*
 * Class:     ParsecSimulation
 * Method:    NativeRemoveReceiver
 * Signature: (I)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeRemoveReceiver
(JNIEnv *env, jobject obj, jint which)
{
  Request r;
  int s;

  r.type = REMOVE_RECEIVER;
  r.which = (int)which;
  s = SendRequest(&r, gPort);

  return 1;
}


/*
 * Class:     ParsecSimulation
 * Method:    NativeAddRouter
 * Signature: (III)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddRouter
(JNIEnv *env, jobject obj, jint router_type, jint domain, jint domaintype, jlong address)
{
  Request r;
  int s;
  char IPA[17];
  if ( router_type == IROUTER)
      r.type = ADD_ROUTER;
  else if ( router_type == BROUTER)
      r.type = ADD_BROUTER;

  r.domain = domain;
  r.domaintype = domaintype;
  r.address = address;
  //printf("PC.c router address %d\n",address);
  s = SendRequest(&r, gPort);
  ReceiveReply(s, (char *)&r, sizeof(Reply));
  return r.which;
}

/*
 * Class:     ParsecSimulation
 * Method:    NativeRemoveRouter
 * Signature: (I)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeRemoveRouter
(JNIEnv *env, jobject obj, jint which)
{
  Request r;
  int s;

  r.type = REMOVE_ROUTER;
  r.which = (int)which;
  s = SendRequest(&r, gPort);
  return 1;
}

/*
 * Class:     ParsecSimulation
 * Method:    NativeAddDirectedEdge
 * Signature: (IIIJJIIIIII)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddDirectedEdge
(JNIEnv *env, jobject obj, jint from, jint to, jint cost, jlong delay,
jlong bw, jint type, jint min_thres, jint max_thres, jint quesize,
jint pquesize, jint which)
{
  Request r;
  int s;

  r.type = ADD_EDGE;
  r.source = (int)from;
  r.dest[0] = (int)to;
  r.cost = (int)cost;
  r.delay = (long)delay;
  r.bw = (long)bw;
  r.quetype = type;
  r.min_thres = min_thres;
  r.max_thres = max_thres;
  r.quesize = quesize;
  r.pquesize = pquesize;
  r.which = (int) which;
  s = SendRequest(&r, gPort);
  return 1;
}


/*
 * Class:     ParsecSimulation
 * Method:    NativeRemoveDirectedEdge
 * Signature: (II)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeRemoveDirectedEdge
(JNIEnv *env, jobject obj, jint from, jint to)
{
  Request r;
  int s;

  r.type = REMOVE_EDGE;
  r.source = (int)from;
  r.dest[0] = (int)to;
  s = SendRequest(&r, gPort);
  return 1;
}

/*
 * Class:     ParsecSimulation
 * Method:    NativeSimulateNSteps
 * Signature: (III)I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeSimulateNSteps
(JNIEnv *env, jobject obj, jint delay, jint nSteps, jint nogui)
{
  int s;
  Request req;
  GetJavaHandles(env, obj);

  req.type = N_STEPS;
  req.which = (int)delay;
  req.cost = (int)nSteps;
  req.source = (int)nogui;

  if (first_time)
  {
    s = SendRequest(&req, gPort);
    //printf("Sending Request for STEPS %d\n",req.cost);
    first_time = 0;
    incomingSocket = s;
    return 1;
  }
  else
  {
    req.type = N_STEPS;
    req.which = (int)delay;
    req.cost = (int)nSteps;
    req.source = (int)nogui;

    write_data(incomingSocket, (char *)&req, sizeof(Request));
    return 1;
  }
}

/*
 * Class:     ParsecSimulation
 * Method:    ReadTimeUpdate
 * Signature: ()V
 */

JNIEXPORT void JNICALL Java_ParsecSimulation_NativeReadTimeUpdate
(JNIEnv *env, jobject obj)
{
  int s;
  Request req;
  GetJavaHandles(env, obj);
  s = getSocketID();
  if (ReceiveReply(s, (char *)&req, sizeof(Request)) == -1)
    perror("ReceiveReply");
  //printf(" recived upcall from %d to %d\n",req.source, req.dest[0]);
  PassSimDataToJava(req,env);
}


/*
 * Class:     ParsecSimulation
 * Method:    NativeQuitSimulation
 * Signature: ()I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeQuitSimulation
(JNIEnv *env, jobject obj)
{
  int s = getSocketID();
  Request req;
  int busy_wait = 1;

  if(s == -1)
  {
    req.type = QUIT;
    s = SendRequest(&req, gPort);
    return;
  }
  req.type = QUIT;

  write_data(s, (char *)&req, sizeof(Request));
  fprintf(stdout, "Send QUIT Request to Driver\n");

  while(busy_wait)
  {
    if(ReceiveReply(s, (char *)&req, sizeof(Request)) == -1)
      perror("ReceiveReply");

    if(req.type == QUIT_ACK)
    {
      busy_wait = 0;
      fprintf(stdout, "Got QUIT_ACK\n");
    }
  }
}


/*
 * Class:     ParsecSimulation
 * Method:    NativeHandoff
 * Signature: (IIII)V
 */

JNIEXPORT void JNICALL Java_ParsecSimulation_NativeHandoff
(JNIEnv *env, jobject obj, jint rec, jint ha, jint oa, jint fa)
{
  Request req;
  req.which = rec;
  req.source = oa;
  req.dest[0] = fa;
  req.cost = ha;	// cost holds the home agent in this case
  req.type = HANDOFF;

  write_data(incomingSocket, (char *)&req, sizeof(Request));
}


/*
 * Class:     ParsecSimulation
 * Method:    NativeResetSimulation
 * Signature: ()I
 */

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeResetSimulation
(JNIEnv *env, jobject obj)
{
  Request r;
  int s;

  r.type = RESET;
  s = SendRequest(&r, gPort);
}

/*
 * GetJavaHandles:
 *    function that initializes soem variables
 *    needed to bind Java and C parts of the code
 */

int GetJavaHandles(JNIEnv *env, jobject obj)
{
  jclass clsTmp;
  if (gJavaEnv == NULL)
  {
    gJavaEnv = env;
    gJavaObj = obj;
  }

  // Get necessary handles for the Java Callback functions (so that we can
  // invoke a Java method in this C file.  (V)V is the
  // (argument-types)return-type signature for the Java method.  V = void

  clsTmp = (*env)->GetObjectClass(env, obj);
  ASSERT((clsTmp != 0), "Could not locate Java class!\n");

  gJavaClass = (*env)->NewGlobalRef(env, clsTmp);
  ASSERT((gJavaClass != 0), "Could not make Java class a Global Ref!\n");
  gJavaCallbackMethodID=(*env)->GetMethodID(env, clsTmp, "UpdateColors", "(IIIIII)V");
  if (gJavaCallbackMethodID==0)
      printf("Can not locate appropriate method");
  obj=(*env)->AllocObject(env,gJavaClass);
  gobj=obj;
  return 1;
}

/*
 * PassSimDataToJava
 *    Function that passes results of simulation to Java Animator
*/

void PassSimDataToJava(Request req, JNIEnv *env)
{
  (*env)->CallVoidMethod(env, gobj, gJavaCallbackMethodID, req.type, req.which,
  req.source,req.dest[0],req.cost, req.dest[0]);
}

/*
 * print IP address in dotted notation
 */

void printIPAddress(long na, char* IPA)
{
  int q, r,l, len=0,t;
  q=na/(int)pow(256,3);
  r=na-q*(int)pow(256,3);
  if (q)
    l = 1+(int)(log(q)/log(10)); 
  else 
    l = 1;
  sprintf(IPA,"%d.",q); 
  len += (l+1);
  q=r/(int)pow(256,2);
  r=r-q*(int)pow(256,2);
  sprintf(IPA+len,"%d.",q); 
  if (q)
    l = 1+(int)(log(q)/log(10)); 
  else 
    l = 1;
  len+=(l+1);

  q=r/256;
  r=r-q*256;
  sprintf(IPA+len,"%d.",q);
  if (q)
    l = 1+(int)(log(q)/log(10)); 
  else 
    l = 1;
  len+=(l+1);

  sprintf(IPA+len,"%d",r);
  if (r)
    l = 1+(int)(log(r)/log(10)); 
  else 
    l = 1;
  len+=l;

  IPA[len]=0;  
}


/*
 * parse IP address from dotted notation in long int
 */

long parseIPAddress(char* IPA)
{
  int i=0, k=0, v = 0;
  long val = 0;

  while(i<strlen(IPA))
  {
    if (IPA[i]!='.')
      v = v*10 + (IPA[i]-'0');
    else
    {
      val = val*256 + v;
      v = 0;
    }
    i++;
  }
  val = val*256 + v;
  return val;	
}

