

# Possible choices:
# -DREAL_DATA to enable real data in packets
# -DTUNNEL to enable IP-in-IP tunneling
# -DGUI_UPCALL send upcalls to the GUI

.SUFFIXES: .pc .o .java .class .c .cpp

CC = /home/sunshine/parsec/bin/pcc
GCC = gcc
CFLAGS =  -g -w -I./sim/include -I/home/sunshine/parsec/include
LDFLAGS = -L.

#Java stuff
JAVAC = /usr/bin/jbuilder/jdk1.3/bin/javac 
JAVAINCL =  -I/usr/bin/jbuilder/jdk1.3/include -I/usr/bin/jbuilder/jdk1.3/include/linux 

SOCKLIB = -lsocket -lxnet 
JAVALIB = -lJavaNativeSocket

# Solaris
PCCFLAGS = -Wall -stack 70000000 -pcc_cc /usr/bin/egcs
RM = rm -f
LN = ln -s
MKDEP = makedepend -DREDHAT
COMPILE.c=$(GCC) $(CFLAGS) $(JAVAINCL) -c
COMPILE.pc=$(CC) $(CFLAGS) $(PCCFLAGS) -c
LINK.c=$(CC) $(CFLAGS) $(PCCFLAGS) $(LDFLAGS)
LINT.c=$(LINT) $(LINTFLAGS) 
LIBS = -lm 

HDRS = ./sim/include/API.h ./sim/include/ip.h  \
       ./sim/include/Common.h  \
       ./sim/include/NetworkUtil.h ./sim/include/messages.h  \
       ./sim/include/ParsecSimulation.h \
       ./sim/include/Util.h  \
       ./sim/include/receiver.h ./sim/include/sender.h \
       ./sim/include/bsdcdefs.h ./sim/include/tcp.h \
       ./sim/include/bsdendian.h ./sim/include/tcp_config.h \
       ./sim/include/channel.h ./sim/include/tcp_fsm.h \
       ./sim/include/tcp_proto.h \
       ./sim/include/tcp_seq.h \
       ./sim/include/config.h ./sim/include/tcp_sim.h \
       ./sim/include/distrib.h ./sim/include/tcp_timer.h \
       ./sim/include/driver.h  ./sim/include/tcp_var.h \
       ./sim/include/dvmrp.h  ./sim/include/tcpip.h \
       ./sim/include/in_pcb.h  ./sim/include/time.h \
       ./sim/include/tcp_app.h \
       ./sim/include/rip.h ./sim/include/stat.h \
       ./sim/include/bgp.h ./sim/include/ia.h 

RSVPOBJS = sim/sender.o sim/stat.o sim/receiver.o  

TCPOBJS = ./sim/tcp/in_pcb.o ./sim/tcp/tcp.o ./sim/tcp/tcp_input.o \
	./sim/tcp/tcp_output.o ./sim/tcp/tcp_subr.o ./sim/tcp/tcp_timer.o \
	./sim/tcp/tcp_usrreq.o ./sim/tcp/tcp_sender.o  ./sim/tcp/tcp_receiver.o

DOBJS = sim/channel.o sim/initialize.o sim/dvmrp.o sim/gui-driver.o  

COBJS = NetworkUtil.o distrib.o ParsecSimulation.o

RIPOBJS = ./sim/rip/rip.o 

IAOBJS = ./sim/incoming/ia.o 

BGPOBJS = ./sim/bgp/bgp.o

JAVA_GUI = ./gui/Edge.class ./gui/Node.class ./gui/IPAddress.class ./gui/Domain.class\
 	./gui/Receiver.class ./gui/Router.class ./gui/Sender.class \
 	./gui/TCPSenderInteraction.class ./gui/TCPReceiverInteraction.class ./gui/TspecInteraction.class\
 	./gui/StatusViewer.class ./gui/Mcast.class ./gui/ReceiverInteraction.class \
 	./gui/Legend.class ./gui/MoveReceiver.class ./gui/BB.class ./gui/LinkInteraction.class \
	./gui/DomainInteraction.class \
 	./gui/Tracer.class ./gui/GraphPanel.class ./gui/ParsecSimulation.class ./gui/Graph.class 

OBJS = $(RSVPOBJS) $(DOBJS) $(COBJS) $(COBJS_AOUT) $(TCPOBJS) $(RIPOBJS) $(BGPOBJS) $(IAOBJS)
RSVPSRCS = $(RSVPOBJS:.o=.pc) 
RIPSRCS =$(RIPOBJS:.o=.pc)
IASRCS =$(IAOBJS:.o=.pc)
BGPSRCS =$(BGPOBJS:.o=.pc)
DSRCS = $(DOBJS:.o=.pc)
TCPSRCS = $(TCPOBJS:.o=.pc)
CSRCS = $(COBJS:.o=.c)
JAVASRCS = $(JAVAC:.class=.java)
SRCS = $(RSVPSRCS) $(DSRCS) $(CSRCS) $(JAVASRCS) $(TCPSRCS) $(RIPSRCS) $(BGPSRCS) $(IASRCS)
LINTS = $(OBJS:.o=.ln)

ALL = gui irlsim
all: $(ALL)

irlsim: rsvp_vers.o $(OBJS) libJavaNativeSocket.so
	$(CC) -g -o ../bin/irlsim rsvp_vers.o $(OBJS) $(LIBS) 

rsvp_vers.c: $(SRCS)
	date +'char vers_comp_date[]="DRSVP Ver $(VERSION), Compiled on: %h %d 19%y at %H:%M";' > $@

.c.o:
	$(COMPILE.c) $<

.pc.o:
	$(COMPILE.pc) $<

NetworkUtil-aout.o:
	$(COMPILE.c) -aout NetworkUtil.c -o NetworkUtil-aout.o
	
ParsecSimulation-aout.o:
	$(COMPILE.c) -aout ParsecSimulation.c -o ParsecSimulation-aout.o 

# -G for solaris, -shared for linux...
libJavaNativeSocket.so: NetworkUtil.o ParsecSimulation.o 
	$(GCC) -shared NetworkUtil.o ParsecSimulation.o -o $@ 

# GUI dependencies:
gui: $(JAVA_GUI)
	cp gui/*.class ../bin/

%.class: %.java
	$(JAVAC) $<

clean: FORCE
	$(RM) ../bin/irlsim ../bin/*.class gui/*.class $(OBJS) rsvp_vers.* *.so core *.core sim/*.pi ./sim/tcp/*.pi ./sim/rip/*.pi ./sim/bgp/*.pi ./sim/incoming/*.pi *% *~

FORCE:

depend:
	makedepend -- $(CFLAGS) $(JAVAINCL) $(SRCS) $(HDRS) -- 
# DO NOT DELETE THIS LINE -- mkdep uses it.


