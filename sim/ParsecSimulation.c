/* 
 * This files borrows the interface generated from javah -jni ParsecSimulation
 * and builds the rest
 *
 * Most of khoi/nathan's style has been maintained
 */

#include <stdio.h>
#include "ParsecSimulation.h"
#include "Common.h"
#define TIME 12	/* XXX Temporary */
#include "Util.h"


/* Forward/external declarations: */

int GetJavaHandles(JNIEnv *, jobject);
void PassSimDataToJava(Request, JNIEnv*);

/* ... and some globals */
static int gPort;
static int incomingPort;
static int incomingSocket;
static JNIEnv *gJavaEnv = NULL;
static jclass gJavaClass = 0;
static jobject gJavaObj, gobj;
static jmethodID gJavaCallbackMethodID;
static jstring string1;
static int first_time = 1;
/* And now on to Java's Native Method definitions */
/*
 * Class:     ParsecSimulation
 * Method:    NativeInitialize
 * Signature: (I[Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeInitialize  (JNIEnv *env, jobject obj, jint serverPort, jobjectArray array)
{
    //printf("Native: Initialize\n");
    gPort = (int) serverPort;
}

/*
 * Class:     ParsecSimulation
 * Method:    NativeAddSender
 * Signature: (JDDDDD)I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddSender (JNIEnv *env, jobject obj, jint domain, jint dest0, jint dest1, jint dest2, 
	jint dest3, jint dest4, jdouble t0, jdouble t1, jdouble t2, jdouble t3, jdouble t4, jdouble t5, jdouble t6, jdouble t7, 
	jint rec_num, jint stype, jint straffic, jint start, jint stop)
{
    Request r;
    int s;
    
    r.type = ADD_SENDER;
    r.domain = domain;
    r.rec_num = rec_num;
    r.dest[0] = dest0;
    r.dest[1] = dest1;
    r.dest[2] = dest2;
    r.dest[3] = dest3;
    r.dest[4] = dest4;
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
    /*r.fh_router = ???? */
    s = SendRequest(&r, gPort);
    ReceiveReply(s, (char *)&r, sizeof(Reply));
    /* close(s); */
    //printf("Native: AddSender\n");
    return r.which;
}	

/*	
 * Class:     ParsecSimulation
 * Method:    NativeAddTracer
 * Signature: (IIII)I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddTracer(JNIEnv *env, jobject obj, jint node, jint src, jint  dst, jint proto) 
{
    Request r;
    int s;

    r.type = ADD_TRACER;
    r.filt.node = node;
    r.filt.src = src;
    r.filt.dst = dst;
    r.filt.proto = proto;
    s = SendRequest(&r, gPort);
    ReceiveReply(s, (char *)&r, sizeof(Reply));
    //printf("Native: AddTracer\n");
    return r.which;
}

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddTCPSender (JNIEnv *env, jobject obj, jint domain, jint dest0, jint dest1, 
	jint dest2, jint dest3, jint dest4, jdouble srate, jint rec_num, jint stype, jint straffic, jint data, jint sleep, jint start) 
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
    /* close(s); */
    //printf("Native: AddTCPSender\n");
    return r.which;
}	

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddTCPReceiver (JNIEnv *env, jobject obj, jint domain)
{
    Request r;
    int s;
    
    r.type = ADD_TCP_RECEIVER;
    r.domain = domain;
    s = SendRequest(&r, gPort);
    ReceiveReply(s, (char *)&r, sizeof(Reply));
    /* close(s); */
    //printf("Native: AddTCPReceiver\n");
    return r.which;
}	


/*
 * Class:     ParsecSimulation
 * Method:    NativeRemoveServer
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeRemoveSender (JNIEnv *env, jobject obj, jint which)
{
    Request r;
    int s;
    
    //printf("Native: RemoveSender\n");
    r.type = REMOVE_SENDER;
    r.which = (int)which;
    
    s = SendRequest(&r, gPort);
    /* close(s); */
    return 1;
}	


/*
 * Class:     ParsecSimulation
 * Method:    NativeAddReceiver
 * Signature: (J)I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddReceiver (JNIEnv *env, jobject obj, jint domain, jlong addr, jint filter)
{
    Request r;
    int s;
    
    //printf("Native: AddReceiver\n");
    r.type = ADD_RECEIVER;
    r.which = (int)addr;
    r.tspecs[0] = (float)filter;
    r.domain = domain;
    s = SendRequest(&r, gPort);
    ReceiveReply(s, (char *)&r, sizeof(Reply));
    /* close(s); */
    return r.which;
}	

/*
 * Class:     ParsecSimulation
 * Method:    NativeRemoveReceiver
 * Signature: ()I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeRemoveReceiver
  (JNIEnv *env, jobject obj, jint which)
{
    Request r;
    int s;
    
    //printf("Native: RemoveReceiver\n");
    r.type = REMOVE_RECEIVER;
    r.which = (int)which;
    s = SendRequest(&r, gPort);
    /* close(s); */
    return 1;
}

/*
 * Class:     ParsecSimulation
 * Method:    NativeAddBB
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddBB (JNIEnv *env, jobject obj, jint domain)
{
	Request r;
	int s;

	//printf("Native: AddBB\n");
	r.type = ADD_BB;
	r.domain = domain;

	s = SendRequest(&r, gPort);
	ReceiveReply(s, (char *)&r, sizeof(Reply));
	/* close(s); */
	//printf("Native: AddBB with id: %d\n", r.which);
	return r.which;
}


/*
 * Class:     ParsecSimulation
 * Method:    NativeAddRouter
 * Signature: ()I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddRouter (JNIEnv *env, jobject obj, jint router_type, jint domain, jint domaintype)
{
    Request r;
    int s;
    
    //printf("Native: AddRouter\n");
    
    if ( router_type == IROUTER)
	r.type = ADD_ROUTER;
    else if ( router_type == BROUTER)
	r.type = ADD_BROUTER;
    
    r.domain = domain;
    r.domaintype = domaintype;
    s = SendRequest(&r, gPort);
    ReceiveReply(s, (char *)&r, sizeof(Reply));
    /* close(s); */
    return r.which;
}	

/*
 * Class:     ParsecSimulation
 * Method:    NativeRemoveRouter
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeRemoveRouter (JNIEnv *env, jobject obj, jint which)
{
    Request r;
    int s;
    
    //printf("Native: RemoveRouter\n");
    r.type = REMOVE_ROUTER;
    r.which = (int)which;
    s = SendRequest(&r, gPort);
    /* close(s); */
    return 1;
}	

/*
 * Class:     ParsecSimulation
 * Method:    NativeAddDirectedEdge
 * Signature: (III)I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeAddDirectedEdge (JNIEnv *env, jobject obj, jint from, jint to, jint cost, jlong delay, jlong bw, jint type, jint min_thres, jint max_thres, jint quesize, jint pquesize, jint which)
{
    Request r;	
    int s;
    
    //printf("Native: AddDirectedEdge\n");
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
    /* close(s); */
    return 1;
}	
/*	
 * Class:     ParsecSimulation
 * Method:    NativeRemoveDirectedEdge
 * Signature: (II)I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeRemoveDirectedEdge (JNIEnv *env, jobject obj, jint from, jint to)
{
    Request r;
    int s;
    
    //printf("Native: RemoveDirectedEdge\n");
    r.type = REMOVE_EDGE;
    r.source = (int)from;
    r.dest[0] = (int)to;
    s = SendRequest(&r, gPort);
    /* close(s); */
}	

/*
 * Class:     ParsecSimulation
 * Method:    NativeSimulateNSteps
 * Signature: (I)II
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeSimulateNSteps (JNIEnv *env, jobject obj, jint delay, jint nSteps, jint nogui)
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
	    printf("Sending Request for STEPS %d\n",req.cost);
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

JNIEXPORT void JNICALL Java_ParsecSimulation_NativeReadTimeUpdate (JNIEnv *env, jobject obj)
{
    int s;
    Request req;
    GetJavaHandles(env, obj);
    s = getSocketID();
    if (ReceiveReply(s, (char *)&req, sizeof(Request)) == -1) 
    {
    	    perror("ReceiveReply");
    }	
    PassSimDataToJava(req,env);
}



/*
 * Class:     ParsecSimulation
 * Method:    NativeQuitSimulation
 * Signature: ()I
 */
JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeQuitSimulation (JNIEnv *env, jobject obj)
{
    int s = getSocketID();
    Request req;
    int busy_wait = 1;
  
    //printf("Native: QuitSimulation\n");

    if(s == -1)
    {
	req.type = QUIT;
	s = SendRequest(&req, gPort);
	//perror("No socket");
	return;
    }
    req.type = QUIT;

    write_data(s, (char *)&req, sizeof(Request));
    fprintf(stdout, "Send QUIT Request to Driver\n");
    return;
/*
    while(busy_wait)
	{
	    if(ReceiveReply(s, (char *)&req, sizeof(Request)) == -1) 
		{
		    perror("ReceiveReply");
		}
	    if(req.type == QUIT_ACK) 
		{
		    busy_wait = 0;
		    fprintf(stdout, "Got QUIT_ACK\n");
		}
	}
*/
}

/*   
 * Class:     ParsecSimulation
 * Method:    NativeHandoff
 * Signature: (IIII)V
 */ 
JNIEXPORT void JNICALL Java_ParsecSimulation_NativeHandoff (JNIEnv *env, jobject obj, jint rec, jint ha, jint oa, jint fa)
{
    Request req;
    //printf("Native: Handoff\n");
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

JNIEXPORT jint JNICALL Java_ParsecSimulation_NativeResetSimulation (JNIEnv *env, jobject obj)
{
    Request r;
    int s;
    
    //printf("Native: ResetSimulation\n");
    r.type = RESET;
    s = SendRequest(&r, gPort);
    /* close(s); */
} 

/* END OF Native Java fuctions definitions, time for some pure C... */


int
GetJavaHandles(JNIEnv *env, jobject obj)
{
    jclass clsTmp;
    if (gJavaEnv == NULL)
	{
	    gJavaEnv = env;
	    gJavaObj = obj;
	}	

    /* Get necessary handles for the Java Callback functions (so that we can
     * invoke a Java method in this C file.  (V)V is the
     * (argument-types)return-type signature for the Java method.  V = void */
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


void PassSimDataToJava(Request req, JNIEnv *env)
{
  (*env)->CallVoidMethod(env, gobj, gJavaCallbackMethodID, req.type, req.which, req.source,req.dest[0],req.cost, req.dest[0]);
}
