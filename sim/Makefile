
DEFINES = -DREADHAT 
# Possible choices:
# -DREAL_DATA to enable real data in packets
# -DTUNNEL to enable IP-in-IP tunneling
# -DGUI_UPCALL send upcalls to the GUI

.SUFFIXES: .pc .o .java .class .c .cpp

CC = /home/sunshine/parsec/bin/pcc
GCC = gcc
CFLAGS =  -g -I./include
CPPFLAGS = $(DEFINES)
LDFLAGS = -L.
#Java stuff
JAVAC = /usr/bin/jbuilder/jdk1.3/bin/javac
JAVAINCL = -I/usr/bin/jbuilder/jdk1.3/include -I/usr/bin/jbuilder/jdk1.3/include/linux 

SOCKLIB = -lsocket -lxnet 
JAVALIB = -lJavaNativeSocket

# Solaris
#PCCFLAGS = -Wall #-ff  -stack 70000000 
RM = rm -f
LN = ln -s
MKDEP = makedepend -DREDHAT
COMPILE.c=$(GCC) $(CFLAGS) $(CPPFLAGS) $(JAVAINCL) -c
COMPILE.pc=$(CC) $(CFLAGS) $(CPPFLAGS) $(PCCFLAGS) -c
LINK.c=$(CC) $(CFLAGS) $(CPPFLAGS) $(PCCFLAGS) $(LDFLAGS)
LINT.c=$(LINT) $(LINTFLAGS) $(CPPFLAGS)
LIBS = -lm 

HDRS = ./include/API.h ./include/ip.h  \
       ./include/Common.h  \
       ./include/NetworkUtil.h ./include/messages.h  \
       ./include/ParsecSimulation.h ./include/path.h \
       ./include/Util.h  \
       ./include/bb.h ./include/receiver.h ./include/sender.h \
       ./include/bsdcdefs.h ./include/tcp.h \
       ./include/bsdendian.h ./include/tcp_config.h \
       ./include/channel.h ./include/tcp_fsm.h \
       ./include/tcp_proto.h \
       ./include/clue.h ./include/tcp_seq.h \
       ./include/config.h ./include/tcp_sim.h \
       ./include/distrib.h ./include/tcp_timer.h \
       ./include/driver.h  ./include/tcp_var.h \
       ./include/dvmrp.h  ./include/tcpip.h \
       ./include/in_pcb.h  ./include/time.h \
       ./include/tcp_app.h ./include/rreq.h \
       ./rip/bellmanford.h ./include/stat.h \
       ./bgp/bgp.h ./incoming/ia.h 

RSVPOBJS =         sender.o stat.o receiver.o rreq.o 

TCPOBJS = ./TCP/in_pcb.o ./TCP/tcp.o ./TCP/tcp_input.o \
	./TCP/tcp_output.o ./TCP/tcp_subr.o ./TCP/tcp_timer.o \
	./TCP/tcp_usrreq.o ./TCP/tcp_sender.o ./TCP/tcp_receiver.o

DOBJS = channel.o initialize.o dvmrp.o gui-driver.o path.o bb.o

COBJS = NetworkUtil.o distrib.o ParsecSimulation.o

RIPOBJS = ./rip/bellmanford.o 

IAOBJS = ./incoming/ia.o 

BGPOBJS = ./bgp/bgp.o

JAVA_GUI = Graph.class GraphPanel.class ParsecSimulation.class \
	TspecInteraction.class Edge.class Node.class \
	Receiver.class Router.class Sender.class \
	TCPSenderInteraction.class TCPReceiverInteraction.class \
	StatusViewer.class Mcast.class ReceiverInteraction.class \
	Legend.class MoveReceiver.class BB.class LinkInteraction.class \
	Tracer.class 

OBJS = $(RSVPOBJS) $(DOBJS) $(COBJS) $(COBJS_AOUT) $(TCPOBJS) $(RIPOBJS) $(BGPOBJS) $(IAOBJS)
RSVPSRCS = $(RSVPOBJS:.o=.pc) 
RIPSRCS =$(RIPOBJS:.o=.pc)
IASRCS =$(IAOBJS:.o=.pc)
BGPSRCS =$(BGPOBJS:.o=.pc)
DSRCS = $(DOBJS:.o=.pc)
TCPSRCS = $(TCPOBJS:.o=.pc)
CSRCS = $(COBJS:.o=.c)
JVVASRCS = $(JAVA_GUI:.class=.java)
SRCS = $(RSVPSRCS) $(DSRCS) $(CSRCS) $(TCPSRCS) $(JAVASRCS) $(RIPSRCS) $(BGPSRCS) $(IASRCS)
LINTS = $(OBJS:.o=.ln)

ALL = irlsim gui
all: $(ALL)

irlsim: rsvp_vers.o $(OBJS) libJavaNativeSocket.so
	$(CC) -g -o $@ rsvp_vers.o $(OBJS) $(LIBS) 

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

.java.class:
	$(JAVAC) $<

clean: FORCE
	$(RM) irlsim $(OBJS) rsvp_vers.* *.so core *.core *.pi ./TCP/*.pi *.class *% *~

FORCE:

depend:
	makedepend -- $(CFLAGS) $(JAVAINCL) $(SRCS) $(HDRS) -- 
# DO NOT DELETE THIS LINE -- mkdep uses it.

sender.o: ./include/sender.h ./include/API.h /usr/include/sys/types.h
sender.o: /usr/include/features.h /usr/include/sys/cdefs.h
sender.o: /usr/include/gnu/stubs.h /usr/include/bits/types.h
sender.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
sender.o: ./include/time.h /usr/include/endian.h /usr/include/bits/endian.h
sender.o: /usr/include/sys/select.h /usr/include/bits/select.h
sender.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
sender.o: ./include/ip.h ./include/Common.h ./include/clue.h
sender.o: /usr/include/stdio.h
sender.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
sender.o: /usr/include/libio.h /usr/include/_G_config.h
sender.o: /usr/include/bits/stdio_lim.h /usr/include/math.h
sender.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
sender.o: /usr/include/bits/mathcalls.h
sender.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
sender.o: ./include/messages.h /usr/include/string.h /usr/include/unistd.h
sender.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
sender.o: /usr/include/getopt.h ./include/path.h ./include/rreq.h
sender.o: /usr/include/stdlib.h /usr/include/alloca.h ./include/debug.h
sender.o: ./include/stat.h
stat.o: ./include/stat.h ./include/dvmrp.h /usr/include/unistd.h
stat.o: /usr/include/features.h /usr/include/sys/cdefs.h
stat.o: /usr/include/gnu/stubs.h /usr/include/bits/posix_opt.h
stat.o: /usr/include/bits/types.h
stat.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
stat.o: /usr/include/bits/confname.h /usr/include/getopt.h ./include/time.h
stat.o: ./include/Common.h ./include/debug.h ./rip/ripvars.h ./include/API.h
stat.o: /usr/include/sys/types.h /usr/include/endian.h
stat.o: /usr/include/bits/endian.h /usr/include/sys/select.h
stat.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
stat.o: /usr/include/sys/sysmacros.h ./include/ip.h ./include/messages.h
stat.o: /usr/include/stdio.h
stat.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
stat.o: /usr/include/libio.h /usr/include/_G_config.h
stat.o: /usr/include/bits/stdio_lim.h /usr/include/stdlib.h
stat.o: /usr/include/alloca.h
receiver.o: ./include/receiver.h /usr/include/string.h
receiver.o: /usr/include/features.h /usr/include/sys/cdefs.h
receiver.o: /usr/include/gnu/stubs.h
receiver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
receiver.o: /usr/include/math.h /usr/include/bits/huge_val.h
receiver.o: /usr/include/bits/mathdef.h /usr/include/bits/mathcalls.h
receiver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
receiver.o: ./include/API.h /usr/include/sys/types.h
receiver.o: /usr/include/bits/types.h ./include/time.h /usr/include/endian.h
receiver.o: /usr/include/bits/endian.h /usr/include/sys/select.h
receiver.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
receiver.o: /usr/include/sys/sysmacros.h ./include/ip.h ./include/Common.h
receiver.o: ./include/dvmrp.h /usr/include/unistd.h
receiver.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
receiver.o: /usr/include/getopt.h ./include/debug.h ./rip/ripvars.h
receiver.o: ./include/clue.h /usr/include/stdio.h
receiver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
receiver.o: /usr/include/libio.h /usr/include/_G_config.h
receiver.o: /usr/include/bits/stdio_lim.h ./include/messages.h
rreq.o: ./include/rreq.h /usr/include/string.h /usr/include/features.h
rreq.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
rreq.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
rreq.o: /usr/include/stdlib.h /usr/include/sys/types.h
rreq.o: /usr/include/bits/types.h ./include/time.h /usr/include/endian.h
rreq.o: /usr/include/bits/endian.h /usr/include/sys/select.h
rreq.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
rreq.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h ./include/API.h
rreq.o: ./include/ip.h ./include/Common.h ./include/debug.h
rreq.o: ./include/messages.h /usr/include/stdio.h
rreq.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
rreq.o: /usr/include/libio.h /usr/include/_G_config.h
rreq.o: /usr/include/bits/stdio_lim.h /usr/include/unistd.h
rreq.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
rreq.o: /usr/include/getopt.h
channel.o: /usr/include/stdlib.h /usr/include/features.h
channel.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
channel.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
channel.o: /usr/include/sys/types.h /usr/include/bits/types.h
channel.o: ./include/time.h /usr/include/endian.h /usr/include/bits/endian.h
channel.o: /usr/include/sys/select.h /usr/include/bits/select.h
channel.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
channel.o: /usr/include/alloca.h /usr/include/stdio.h
channel.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
channel.o: /usr/include/libio.h /usr/include/_G_config.h
channel.o: /usr/include/bits/stdio_lim.h /usr/include/strings.h
channel.o: /usr/include/sys/time.h /usr/include/bits/time.h
channel.o: ./include/channel.h ./include/dvmrp.h /usr/include/unistd.h
channel.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
channel.o: /usr/include/getopt.h ./include/Common.h ./include/debug.h
channel.o: ./rip/ripvars.h ./include/API.h ./include/ip.h /usr/include/math.h
channel.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
channel.o: /usr/include/bits/mathcalls.h
channel.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
channel.o: /usr/include/assert.h ./include/messages.h ./include/path.h
channel.o: /usr/include/string.h ./include/clue.h ./include/rreq.h
channel.o: ./include/red.h ./include/tcp.h ./include/tcpip.h ./include/stat.h
initialize.o: /usr/include/stdio.h /usr/include/features.h
initialize.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
initialize.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
initialize.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
initialize.o: /usr/include/bits/types.h /usr/include/libio.h
initialize.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
initialize.o: /usr/include/stdlib.h /usr/include/sys/types.h ./include/time.h
initialize.o: /usr/include/endian.h /usr/include/bits/endian.h
initialize.o: /usr/include/sys/select.h /usr/include/bits/select.h
initialize.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
initialize.o: /usr/include/alloca.h /usr/include/limits.h
initialize.o: /usr/include/bits/posix1_lim.h /usr/include/bits/local_lim.h
initialize.o: /usr/include/linux/limits.h /usr/include/bits/posix2_lim.h
initialize.o: /usr/include/strings.h ./include/API.h ./include/ip.h
initialize.o: ./include/Common.h ./include/dvmrp.h /usr/include/unistd.h
initialize.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
initialize.o: /usr/include/getopt.h ./include/debug.h ./rip/ripvars.h
initialize.o: ./include/driver.h /usr/include/math.h
initialize.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
initialize.o: /usr/include/bits/mathcalls.h
initialize.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
dvmrp.o: /usr/include/stdlib.h /usr/include/features.h
dvmrp.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
dvmrp.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
dvmrp.o: /usr/include/sys/types.h /usr/include/bits/types.h ./include/time.h
dvmrp.o: /usr/include/endian.h /usr/include/bits/endian.h
dvmrp.o: /usr/include/sys/select.h /usr/include/bits/select.h
dvmrp.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
dvmrp.o: /usr/include/alloca.h /usr/include/stdio.h
dvmrp.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
dvmrp.o: /usr/include/libio.h /usr/include/_G_config.h
dvmrp.o: /usr/include/bits/stdio_lim.h /usr/include/strings.h
dvmrp.o: /usr/include/string.h /usr/include/assert.h ./include/API.h
dvmrp.o: ./include/ip.h ./include/Common.h ./include/messages.h
dvmrp.o: ./include/dvmrp.h /usr/include/unistd.h
dvmrp.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
dvmrp.o: /usr/include/getopt.h ./include/debug.h ./rip/ripvars.h
gui-driver.o: /usr/include/stdio.h /usr/include/features.h
gui-driver.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
gui-driver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
gui-driver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
gui-driver.o: /usr/include/bits/types.h /usr/include/libio.h
gui-driver.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
gui-driver.o: /usr/include/errno.h /usr/include/bits/errno.h
gui-driver.o: /usr/include/linux/errno.h /usr/include/asm/errno.h
gui-driver.o: /usr/include/unistd.h /usr/include/bits/posix_opt.h
gui-driver.o: /usr/include/bits/confname.h /usr/include/getopt.h
gui-driver.o: ./include/Common.h ./include/API.h /usr/include/sys/types.h
gui-driver.o: ./include/time.h /usr/include/endian.h
gui-driver.o: /usr/include/bits/endian.h /usr/include/sys/select.h
gui-driver.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
gui-driver.o: /usr/include/sys/sysmacros.h ./include/ip.h ./include/dvmrp.h
gui-driver.o: ./include/debug.h ./rip/ripvars.h ./include/rreq.h
gui-driver.o: /usr/include/string.h /usr/include/stdlib.h
gui-driver.o: /usr/include/alloca.h ./include/messages.h ./include/driver.h
gui-driver.o: /usr/include/math.h /usr/include/bits/huge_val.h
gui-driver.o: /usr/include/bits/mathdef.h /usr/include/bits/mathcalls.h
gui-driver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
gui-driver.o: rip/bellmanford.h rip/ripvars.h incoming/ia.h incoming/iavars.h
gui-driver.o: ./include/Util.h /usr/include/assert.h ./include/stat.h
gui-driver.o: bgp/bgp.h include/dvmrp.h include/API.h
path.o: ./include/path.h /usr/include/string.h /usr/include/features.h
path.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
path.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
path.o: ./include/API.h /usr/include/sys/types.h /usr/include/bits/types.h
path.o: ./include/time.h /usr/include/endian.h /usr/include/bits/endian.h
path.o: /usr/include/sys/select.h /usr/include/bits/select.h
path.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
path.o: ./include/ip.h ./include/Common.h ./include/clue.h
path.o: /usr/include/stdio.h
path.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
path.o: /usr/include/libio.h /usr/include/_G_config.h
path.o: /usr/include/bits/stdio_lim.h /usr/include/math.h
path.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
path.o: /usr/include/bits/mathcalls.h
path.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
path.o: ./include/messages.h /usr/include/stdlib.h /usr/include/alloca.h
bb.o: ./include/bb.h /usr/include/string.h /usr/include/features.h
bb.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
bb.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
bb.o: ./include/driver.h /usr/include/math.h /usr/include/bits/huge_val.h
bb.o: /usr/include/bits/mathdef.h /usr/include/bits/mathcalls.h
bb.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
bb.o: ./include/debug.h ./include/API.h /usr/include/sys/types.h
bb.o: /usr/include/bits/types.h ./include/time.h /usr/include/endian.h
bb.o: /usr/include/bits/endian.h /usr/include/sys/select.h
bb.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
bb.o: /usr/include/sys/sysmacros.h ./include/ip.h ./include/Common.h
bb.o: ./include/rreq.h /usr/include/stdlib.h /usr/include/alloca.h
bb.o: ./include/messages.h /usr/include/stdio.h
bb.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
bb.o: /usr/include/libio.h /usr/include/_G_config.h
bb.o: /usr/include/bits/stdio_lim.h /usr/include/unistd.h
bb.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
bb.o: /usr/include/getopt.h
NetworkUtil.o: ./include/NetworkUtil.h /usr/include/sys/utsname.h
NetworkUtil.o: /usr/include/features.h /usr/include/sys/cdefs.h
NetworkUtil.o: /usr/include/gnu/stubs.h /usr/include/bits/utsname.h
NetworkUtil.o: /usr/include/stdlib.h
NetworkUtil.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
NetworkUtil.o: /usr/include/sys/types.h /usr/include/bits/types.h
NetworkUtil.o: ./include/time.h /usr/include/endian.h
NetworkUtil.o: /usr/include/bits/endian.h /usr/include/sys/select.h
NetworkUtil.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
NetworkUtil.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
NetworkUtil.o: /usr/include/sys/errno.h /usr/include/errno.h
NetworkUtil.o: /usr/include/bits/errno.h /usr/include/linux/errno.h
NetworkUtil.o: /usr/include/asm/errno.h /usr/include/string.h
NetworkUtil.o: /usr/include/sys/wait.h /usr/include/bits/waitflags.h
NetworkUtil.o: /usr/include/bits/waitstatus.h /usr/include/bits/siginfo.h
NetworkUtil.o: /usr/include/netinet/in.h /usr/include/limits.h
NetworkUtil.o: /usr/include/bits/posix1_lim.h /usr/include/bits/local_lim.h
NetworkUtil.o: /usr/include/linux/limits.h /usr/include/bits/posix2_lim.h
NetworkUtil.o: /usr/include/stdint.h /usr/include/bits/wordsize.h
NetworkUtil.o: /usr/include/bits/socket.h /usr/include/bits/sockaddr.h
NetworkUtil.o: /usr/include/asm/socket.h /usr/include/asm/sockios.h
NetworkUtil.o: /usr/include/bits/in.h /usr/include/bits/byteswap.h
NetworkUtil.o: /usr/include/sys/socket.h /usr/include/unistd.h
NetworkUtil.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
NetworkUtil.o: /usr/include/getopt.h /usr/include/sys/time.h
NetworkUtil.o: /usr/include/bits/time.h /usr/include/dirent.h
NetworkUtil.o: /usr/include/bits/dirent.h /usr/include/netdb.h
NetworkUtil.o: /usr/include/rpc/netdb.h ./include/Common.h ./include/Util.h
NetworkUtil.o: /usr/include/assert.h /usr/include/stdio.h
NetworkUtil.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
NetworkUtil.o: /usr/include/libio.h /usr/include/_G_config.h
NetworkUtil.o: /usr/include/bits/stdio_lim.h
distrib.o: /usr/include/math.h /usr/include/features.h
distrib.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
distrib.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
distrib.o: /usr/include/bits/mathcalls.h
distrib.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
distrib.o: ./include/distrib.h
ParsecSimulation.o: /usr/include/stdio.h /usr/include/features.h
ParsecSimulation.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
ParsecSimulation.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
ParsecSimulation.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
ParsecSimulation.o: /usr/include/bits/types.h /usr/include/libio.h
ParsecSimulation.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
ParsecSimulation.o: ./include/ParsecSimulation.h
ParsecSimulation.o: /usr/bin/jbuilder/jdk1.3/include/jni.h
ParsecSimulation.o: /usr/bin/jbuilder/jdk1.3/include/jni_md.h
ParsecSimulation.o: ./include/Common.h ./include/Util.h /usr/include/assert.h
./TCP/in_pcb.o: /usr/include/stdio.h /usr/include/features.h
./TCP/in_pcb.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./TCP/in_pcb.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./TCP/in_pcb.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./TCP/in_pcb.o: /usr/include/bits/types.h /usr/include/libio.h
./TCP/in_pcb.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
./TCP/in_pcb.o: /usr/include/stdlib.h /usr/include/sys/types.h
./TCP/in_pcb.o: ./include/time.h /usr/include/endian.h
./TCP/in_pcb.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./TCP/in_pcb.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./TCP/in_pcb.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./TCP/in_pcb.o: /usr/include/string.h ./include/API.h ./include/ip.h
./TCP/in_pcb.o: ./include/Common.h ./include/in_pcb.h ./include/tcp.h
./TCP/in_pcb.o: ./include/tcp_proto.h ./include/tcpip.h ./include/tcp_sim.h
./TCP/in_pcb.o: /usr/include/unistd.h /usr/include/bits/posix_opt.h
./TCP/in_pcb.o: /usr/include/bits/confname.h /usr/include/getopt.h
./TCP/in_pcb.o: ./include/tcp_var.h ./include/tcp_seq.h ./include/tcp_timer.h
./TCP/in_pcb.o: ./include/debug.h
./TCP/tcp.o: /usr/include/stdio.h /usr/include/features.h
./TCP/tcp.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./TCP/tcp.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./TCP/tcp.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./TCP/tcp.o: /usr/include/bits/types.h /usr/include/libio.h
./TCP/tcp.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
./TCP/tcp.o: /usr/include/stdlib.h /usr/include/sys/types.h ./include/time.h
./TCP/tcp.o: /usr/include/endian.h /usr/include/bits/endian.h
./TCP/tcp.o: /usr/include/sys/select.h /usr/include/bits/select.h
./TCP/tcp.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
./TCP/tcp.o: /usr/include/alloca.h /usr/include/string.h ./include/API.h
./TCP/tcp.o: ./include/ip.h ./include/Common.h ./include/messages.h
./TCP/tcp.o: ./include/in_pcb.h ./include/tcp.h ./include/tcpip.h
./TCP/tcp.o: ./include/tcp_fsm.h ./include/tcp_proto.h ./include/tcp_sim.h
./TCP/tcp.o: /usr/include/unistd.h /usr/include/bits/posix_opt.h
./TCP/tcp.o: /usr/include/bits/confname.h /usr/include/getopt.h
./TCP/tcp.o: ./include/tcp_var.h ./include/tcp_seq.h ./include/tcp_timer.h
./TCP/tcp.o: ./include/debug.h
./TCP/tcp_input.o: /usr/include/stdio.h /usr/include/features.h
./TCP/tcp_input.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./TCP/tcp_input.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./TCP/tcp_input.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./TCP/tcp_input.o: /usr/include/bits/types.h /usr/include/libio.h
./TCP/tcp_input.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
./TCP/tcp_input.o: /usr/include/stdlib.h /usr/include/sys/types.h
./TCP/tcp_input.o: ./include/time.h /usr/include/endian.h
./TCP/tcp_input.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./TCP/tcp_input.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./TCP/tcp_input.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./TCP/tcp_input.o: /usr/include/string.h ./include/API.h ./include/ip.h
./TCP/tcp_input.o: ./include/Common.h ./include/in_pcb.h ./include/tcp.h
./TCP/tcp_input.o: ./include/tcpip.h ./include/tcp_config.h
./TCP/tcp_input.o: ./include/tcp_fsm.h ./include/tcp_proto.h
./TCP/tcp_input.o: ./include/tcp_sim.h /usr/include/unistd.h
./TCP/tcp_input.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
./TCP/tcp_input.o: /usr/include/getopt.h ./include/tcp_var.h
./TCP/tcp_input.o: ./include/tcp_seq.h ./include/tcp_timer.h
./TCP/tcp_input.o: ./include/debug.h
./TCP/tcp_output.o: /usr/include/stdio.h /usr/include/features.h
./TCP/tcp_output.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./TCP/tcp_output.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./TCP/tcp_output.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./TCP/tcp_output.o: /usr/include/bits/types.h /usr/include/libio.h
./TCP/tcp_output.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
./TCP/tcp_output.o: /usr/include/stdlib.h /usr/include/sys/types.h
./TCP/tcp_output.o: ./include/time.h /usr/include/endian.h
./TCP/tcp_output.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./TCP/tcp_output.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./TCP/tcp_output.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./TCP/tcp_output.o: /usr/include/string.h ./include/API.h ./include/ip.h
./TCP/tcp_output.o: ./include/Common.h ./include/messages.h
./TCP/tcp_output.o: ./include/in_pcb.h ./include/tcp.h ./include/tcpip.h
./TCP/tcp_output.o: ./include/tcp_fsm.h ./include/tcp_proto.h
./TCP/tcp_output.o: ./include/tcp_sim.h /usr/include/unistd.h
./TCP/tcp_output.o: /usr/include/bits/posix_opt.h
./TCP/tcp_output.o: /usr/include/bits/confname.h /usr/include/getopt.h
./TCP/tcp_output.o: ./include/tcp_var.h ./include/tcp_seq.h
./TCP/tcp_output.o: ./include/tcp_timer.h ./include/debug.h ./include/stat.h
./TCP/tcp_subr.o: /usr/include/stdio.h /usr/include/features.h
./TCP/tcp_subr.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./TCP/tcp_subr.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./TCP/tcp_subr.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./TCP/tcp_subr.o: /usr/include/bits/types.h /usr/include/libio.h
./TCP/tcp_subr.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
./TCP/tcp_subr.o: /usr/include/stdlib.h /usr/include/sys/types.h
./TCP/tcp_subr.o: ./include/time.h /usr/include/endian.h
./TCP/tcp_subr.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./TCP/tcp_subr.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./TCP/tcp_subr.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./TCP/tcp_subr.o: /usr/include/string.h ./include/API.h ./include/ip.h
./TCP/tcp_subr.o: ./include/Common.h ./include/in_pcb.h ./include/tcp.h
./TCP/tcp_subr.o: ./include/tcpip.h ./include/tcp_config.h
./TCP/tcp_subr.o: ./include/tcp_fsm.h ./include/tcp_proto.h
./TCP/tcp_subr.o: ./include/tcp_sim.h /usr/include/unistd.h
./TCP/tcp_subr.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
./TCP/tcp_subr.o: /usr/include/getopt.h ./include/tcp_var.h
./TCP/tcp_subr.o: ./include/tcp_seq.h ./include/tcp_timer.h ./include/debug.h
./TCP/tcp_timer.o: /usr/include/stdio.h /usr/include/features.h
./TCP/tcp_timer.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./TCP/tcp_timer.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./TCP/tcp_timer.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./TCP/tcp_timer.o: /usr/include/bits/types.h /usr/include/libio.h
./TCP/tcp_timer.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
./TCP/tcp_timer.o: /usr/include/stdlib.h /usr/include/sys/types.h
./TCP/tcp_timer.o: ./include/time.h /usr/include/endian.h
./TCP/tcp_timer.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./TCP/tcp_timer.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./TCP/tcp_timer.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./TCP/tcp_timer.o: ./include/API.h ./include/ip.h ./include/Common.h
./TCP/tcp_timer.o: ./include/in_pcb.h ./include/tcp.h ./include/tcpip.h
./TCP/tcp_timer.o: ./include/tcp_config.h ./include/tcp_fsm.h
./TCP/tcp_timer.o: ./include/tcp_proto.h ./include/tcp_sim.h
./TCP/tcp_timer.o: /usr/include/unistd.h /usr/include/bits/posix_opt.h
./TCP/tcp_timer.o: /usr/include/bits/confname.h /usr/include/getopt.h
./TCP/tcp_timer.o: ./include/tcp_var.h ./include/tcp_seq.h
./TCP/tcp_timer.o: ./include/tcp_timer.h ./include/debug.h
./TCP/tcp_usrreq.o: /usr/include/stdio.h /usr/include/features.h
./TCP/tcp_usrreq.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./TCP/tcp_usrreq.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./TCP/tcp_usrreq.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./TCP/tcp_usrreq.o: /usr/include/bits/types.h /usr/include/libio.h
./TCP/tcp_usrreq.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
./TCP/tcp_usrreq.o: /usr/include/stdlib.h /usr/include/sys/types.h
./TCP/tcp_usrreq.o: ./include/time.h /usr/include/endian.h
./TCP/tcp_usrreq.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./TCP/tcp_usrreq.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./TCP/tcp_usrreq.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./TCP/tcp_usrreq.o: ./include/API.h ./include/ip.h ./include/Common.h
./TCP/tcp_usrreq.o: ./include/in_pcb.h ./include/tcp_config.h
./TCP/tcp_usrreq.o: ./include/tcp_fsm.h ./include/tcp.h ./include/tcp_proto.h
./TCP/tcp_usrreq.o: ./include/tcpip.h ./include/tcp_sim.h
./TCP/tcp_usrreq.o: /usr/include/unistd.h /usr/include/bits/posix_opt.h
./TCP/tcp_usrreq.o: /usr/include/bits/confname.h /usr/include/getopt.h
./TCP/tcp_usrreq.o: ./include/tcp_var.h ./include/tcp_seq.h
./TCP/tcp_usrreq.o: ./include/tcp_timer.h ./include/debug.h
./TCP/tcp_sender.o: /usr/include/stdio.h /usr/include/features.h
./TCP/tcp_sender.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./TCP/tcp_sender.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./TCP/tcp_sender.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./TCP/tcp_sender.o: /usr/include/bits/types.h /usr/include/libio.h
./TCP/tcp_sender.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
./TCP/tcp_sender.o: /usr/include/stdlib.h /usr/include/sys/types.h
./TCP/tcp_sender.o: ./include/time.h /usr/include/endian.h
./TCP/tcp_sender.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./TCP/tcp_sender.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./TCP/tcp_sender.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./TCP/tcp_sender.o: /usr/include/math.h /usr/include/bits/huge_val.h
./TCP/tcp_sender.o: /usr/include/bits/mathdef.h /usr/include/bits/mathcalls.h
./TCP/tcp_sender.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./TCP/tcp_sender.o: /usr/include/assert.h /usr/include/string.h
./TCP/tcp_sender.o: ./include/API.h ./include/ip.h ./include/Common.h
./TCP/tcp_sender.o: ./include/messages.h ./include/tcp_app.h
./TCP/tcp_sender.o: /usr/include/unistd.h /usr/include/bits/posix_opt.h
./TCP/tcp_sender.o: /usr/include/bits/confname.h /usr/include/getopt.h
./TCP/tcp_sender.o: ./include/debug.h ./include/stat.h
./TCP/tcp_receiver.o: /usr/include/stdio.h /usr/include/features.h
./TCP/tcp_receiver.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./TCP/tcp_receiver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./TCP/tcp_receiver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./TCP/tcp_receiver.o: /usr/include/bits/types.h /usr/include/libio.h
./TCP/tcp_receiver.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
./TCP/tcp_receiver.o: /usr/include/stdlib.h /usr/include/sys/types.h
./TCP/tcp_receiver.o: ./include/time.h /usr/include/endian.h
./TCP/tcp_receiver.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./TCP/tcp_receiver.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./TCP/tcp_receiver.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./TCP/tcp_receiver.o: /usr/include/math.h /usr/include/bits/huge_val.h
./TCP/tcp_receiver.o: /usr/include/bits/mathdef.h
./TCP/tcp_receiver.o: /usr/include/bits/mathcalls.h
./TCP/tcp_receiver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./TCP/tcp_receiver.o: /usr/include/assert.h /usr/include/string.h
./TCP/tcp_receiver.o: ./include/API.h ./include/ip.h ./include/Common.h
./TCP/tcp_receiver.o: ./include/messages.h ./include/tcp_app.h
./TCP/tcp_receiver.o: /usr/include/unistd.h /usr/include/bits/posix_opt.h
./TCP/tcp_receiver.o: /usr/include/bits/confname.h /usr/include/getopt.h
./TCP/tcp_receiver.o: ./include/debug.h
./rip/bellmanford.o: /usr/include/stdlib.h /usr/include/features.h
./rip/bellmanford.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./rip/bellmanford.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./rip/bellmanford.o: /usr/include/sys/types.h /usr/include/bits/types.h
./rip/bellmanford.o: ./include/time.h /usr/include/endian.h
./rip/bellmanford.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./rip/bellmanford.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./rip/bellmanford.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./rip/bellmanford.o: /usr/include/stdio.h
./rip/bellmanford.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./rip/bellmanford.o: /usr/include/libio.h /usr/include/_G_config.h
./rip/bellmanford.o: /usr/include/bits/stdio_lim.h /usr/include/string.h
./rip/bellmanford.o: /usr/include/assert.h /usr/include/math.h
./rip/bellmanford.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
./rip/bellmanford.o: /usr/include/bits/mathcalls.h
./rip/bellmanford.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./rip/bellmanford.o: ./rip/bellmanford.h rip/ripvars.h ./include/messages.h
./rip/bellmanford.o: ./incoming/ia.h ./rip/ripvars.h ./include/API.h
./rip/bellmanford.o: ./include/ip.h ./include/Common.h incoming/iavars.h
./rip/bellmanford.o: ./include/stat.h /usr/include/limits.h
./rip/bellmanford.o: /usr/include/bits/posix1_lim.h
./rip/bellmanford.o: /usr/include/bits/local_lim.h
./rip/bellmanford.o: /usr/include/linux/limits.h
./rip/bellmanford.o: /usr/include/bits/posix2_lim.h
./bgp/bgp.o: /usr/include/stdlib.h /usr/include/features.h
./bgp/bgp.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./bgp/bgp.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./bgp/bgp.o: /usr/include/sys/types.h /usr/include/bits/types.h
./bgp/bgp.o: ./include/time.h /usr/include/endian.h
./bgp/bgp.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./bgp/bgp.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./bgp/bgp.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./bgp/bgp.o: /usr/include/stdio.h
./bgp/bgp.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./bgp/bgp.o: /usr/include/libio.h /usr/include/_G_config.h
./bgp/bgp.o: /usr/include/bits/stdio_lim.h /usr/include/string.h
./bgp/bgp.o: /usr/include/assert.h /usr/include/math.h
./bgp/bgp.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
./bgp/bgp.o: /usr/include/bits/mathcalls.h
./bgp/bgp.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./bgp/bgp.o: include/dvmrp.h include/API.h ./rip/bellmanford.h rip/ripvars.h
./bgp/bgp.o: ./incoming/ia.h ./rip/ripvars.h ./include/API.h ./include/ip.h
./bgp/bgp.o: ./include/Common.h incoming/iavars.h ./bgp/bgp.h
./bgp/bgp.o: ./include/stat.h ./include/messages.h /usr/include/limits.h
./bgp/bgp.o: /usr/include/bits/posix1_lim.h /usr/include/bits/local_lim.h
./bgp/bgp.o: /usr/include/linux/limits.h /usr/include/bits/posix2_lim.h
./incoming/ia.o: /usr/include/stdlib.h /usr/include/features.h
./incoming/ia.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./incoming/ia.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./incoming/ia.o: /usr/include/sys/types.h /usr/include/bits/types.h
./incoming/ia.o: ./include/time.h /usr/include/endian.h
./incoming/ia.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./incoming/ia.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./incoming/ia.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./incoming/ia.o: /usr/include/stdio.h
./incoming/ia.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./incoming/ia.o: /usr/include/libio.h /usr/include/_G_config.h
./incoming/ia.o: /usr/include/bits/stdio_lim.h /usr/include/string.h
./incoming/ia.o: /usr/include/assert.h /usr/include/math.h
./incoming/ia.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
./incoming/ia.o: /usr/include/bits/mathcalls.h
./incoming/ia.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./incoming/ia.o: ./incoming/ia.h ./rip/ripvars.h ./include/API.h
./incoming/ia.o: ./include/ip.h ./include/Common.h incoming/iavars.h
./incoming/ia.o: ./include/stat.h ./include/messages.h /usr/include/limits.h
./incoming/ia.o: /usr/include/bits/posix1_lim.h /usr/include/bits/local_lim.h
./incoming/ia.o: /usr/include/linux/limits.h /usr/include/bits/posix2_lim.h
./include/API.o: /usr/include/sys/types.h /usr/include/features.h
./include/API.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/API.o: /usr/include/bits/types.h
./include/API.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/API.o: ./include/time.h /usr/include/endian.h
./include/API.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./include/API.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./include/API.o: /usr/include/sys/sysmacros.h ./include/ip.h
./include/API.o: ./include/Common.h
./include/ip.o: /usr/include/sys/types.h /usr/include/features.h
./include/ip.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/ip.o: /usr/include/bits/types.h
./include/ip.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/ip.o: ./include/time.h /usr/include/endian.h
./include/ip.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./include/ip.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./include/ip.o: /usr/include/sys/sysmacros.h
./include/NetworkUtil.o: /usr/include/sys/utsname.h /usr/include/features.h
./include/NetworkUtil.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/NetworkUtil.o: /usr/include/bits/utsname.h /usr/include/stdlib.h
./include/NetworkUtil.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/NetworkUtil.o: /usr/include/sys/types.h /usr/include/bits/types.h
./include/NetworkUtil.o: ./include/time.h /usr/include/endian.h
./include/NetworkUtil.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./include/NetworkUtil.o: /usr/include/bits/select.h
./include/NetworkUtil.o: /usr/include/bits/sigset.h
./include/NetworkUtil.o: /usr/include/sys/sysmacros.h /usr/include/alloca.h
./include/NetworkUtil.o: /usr/include/sys/errno.h /usr/include/errno.h
./include/NetworkUtil.o: /usr/include/bits/errno.h /usr/include/linux/errno.h
./include/NetworkUtil.o: /usr/include/asm/errno.h /usr/include/string.h
./include/NetworkUtil.o: /usr/include/sys/wait.h
./include/NetworkUtil.o: /usr/include/bits/waitflags.h
./include/NetworkUtil.o: /usr/include/bits/waitstatus.h
./include/NetworkUtil.o: /usr/include/bits/siginfo.h
./include/NetworkUtil.o: /usr/include/netinet/in.h /usr/include/limits.h
./include/NetworkUtil.o: /usr/include/bits/posix1_lim.h
./include/NetworkUtil.o: /usr/include/bits/local_lim.h
./include/NetworkUtil.o: /usr/include/linux/limits.h
./include/NetworkUtil.o: /usr/include/bits/posix2_lim.h /usr/include/stdint.h
./include/NetworkUtil.o: /usr/include/bits/wordsize.h
./include/NetworkUtil.o: /usr/include/bits/socket.h
./include/NetworkUtil.o: /usr/include/bits/sockaddr.h
./include/NetworkUtil.o: /usr/include/asm/socket.h /usr/include/asm/sockios.h
./include/NetworkUtil.o: /usr/include/bits/in.h /usr/include/bits/byteswap.h
./include/NetworkUtil.o: /usr/include/sys/socket.h /usr/include/unistd.h
./include/NetworkUtil.o: /usr/include/bits/posix_opt.h
./include/NetworkUtil.o: /usr/include/bits/confname.h /usr/include/getopt.h
./include/NetworkUtil.o: /usr/include/sys/time.h /usr/include/bits/time.h
./include/NetworkUtil.o: /usr/include/dirent.h /usr/include/bits/dirent.h
./include/NetworkUtil.o: /usr/include/netdb.h /usr/include/rpc/netdb.h
./include/NetworkUtil.o: ./include/Common.h
./include/messages.o: /usr/include/stdio.h /usr/include/features.h
./include/messages.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/messages.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/messages.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./include/messages.o: /usr/include/bits/types.h /usr/include/libio.h
./include/messages.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
./include/ParsecSimulation.o: /usr/bin/jbuilder/jdk1.3/include/jni.h
./include/ParsecSimulation.o: /usr/include/stdio.h /usr/include/features.h
./include/ParsecSimulation.o: /usr/include/sys/cdefs.h
./include/ParsecSimulation.o: /usr/include/gnu/stubs.h
./include/ParsecSimulation.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/ParsecSimulation.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./include/ParsecSimulation.o: /usr/include/bits/types.h /usr/include/libio.h
./include/ParsecSimulation.o: /usr/include/_G_config.h
./include/ParsecSimulation.o: /usr/include/bits/stdio_lim.h
./include/ParsecSimulation.o: /usr/bin/jbuilder/jdk1.3/include/jni_md.h
./include/path.o: /usr/include/string.h /usr/include/features.h
./include/path.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/path.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/path.o: ./include/API.h /usr/include/sys/types.h
./include/path.o: /usr/include/bits/types.h ./include/time.h
./include/path.o: /usr/include/endian.h /usr/include/bits/endian.h
./include/path.o: /usr/include/sys/select.h /usr/include/bits/select.h
./include/path.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
./include/path.o: ./include/ip.h ./include/Common.h ./include/clue.h
./include/path.o: /usr/include/stdio.h
./include/path.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./include/path.o: /usr/include/libio.h /usr/include/_G_config.h
./include/path.o: /usr/include/bits/stdio_lim.h /usr/include/math.h
./include/path.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
./include/path.o: /usr/include/bits/mathcalls.h
./include/path.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./include/path.o: ./include/messages.h
./include/Util.o: /usr/include/assert.h /usr/include/features.h
./include/Util.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/bb.o: /usr/include/string.h /usr/include/features.h
./include/bb.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/bb.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/bb.o: ./include/driver.h /usr/include/math.h
./include/bb.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
./include/bb.o: /usr/include/bits/mathcalls.h
./include/bb.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./include/bb.o: ./include/debug.h ./include/API.h /usr/include/sys/types.h
./include/bb.o: /usr/include/bits/types.h ./include/time.h
./include/bb.o: /usr/include/endian.h /usr/include/bits/endian.h
./include/bb.o: /usr/include/sys/select.h /usr/include/bits/select.h
./include/bb.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
./include/bb.o: ./include/ip.h ./include/Common.h ./include/rreq.h
./include/bb.o: /usr/include/stdlib.h /usr/include/alloca.h
./include/bb.o: ./include/messages.h /usr/include/stdio.h
./include/bb.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./include/bb.o: /usr/include/libio.h /usr/include/_G_config.h
./include/bb.o: /usr/include/bits/stdio_lim.h /usr/include/unistd.h
./include/bb.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
./include/bb.o: /usr/include/getopt.h
./include/receiver.o: /usr/include/string.h /usr/include/features.h
./include/receiver.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/receiver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/receiver.o: /usr/include/math.h /usr/include/bits/huge_val.h
./include/receiver.o: /usr/include/bits/mathdef.h
./include/receiver.o: /usr/include/bits/mathcalls.h
./include/receiver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./include/receiver.o: ./include/API.h /usr/include/sys/types.h
./include/receiver.o: /usr/include/bits/types.h ./include/time.h
./include/receiver.o: /usr/include/endian.h /usr/include/bits/endian.h
./include/receiver.o: /usr/include/sys/select.h /usr/include/bits/select.h
./include/receiver.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
./include/receiver.o: ./include/ip.h ./include/Common.h ./include/dvmrp.h
./include/receiver.o: /usr/include/unistd.h /usr/include/bits/posix_opt.h
./include/receiver.o: /usr/include/bits/confname.h /usr/include/getopt.h
./include/receiver.o: ./include/debug.h ./rip/ripvars.h ./include/clue.h
./include/receiver.o: /usr/include/stdio.h
./include/receiver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./include/receiver.o: /usr/include/libio.h /usr/include/_G_config.h
./include/receiver.o: /usr/include/bits/stdio_lim.h ./include/messages.h
./include/sender.o: ./include/API.h /usr/include/sys/types.h
./include/sender.o: /usr/include/features.h /usr/include/sys/cdefs.h
./include/sender.o: /usr/include/gnu/stubs.h /usr/include/bits/types.h
./include/sender.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/sender.o: ./include/time.h /usr/include/endian.h
./include/sender.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./include/sender.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./include/sender.o: /usr/include/sys/sysmacros.h ./include/ip.h
./include/sender.o: ./include/Common.h ./include/clue.h /usr/include/stdio.h
./include/sender.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./include/sender.o: /usr/include/libio.h /usr/include/_G_config.h
./include/sender.o: /usr/include/bits/stdio_lim.h /usr/include/math.h
./include/sender.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
./include/sender.o: /usr/include/bits/mathcalls.h
./include/sender.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./include/sender.o: ./include/messages.h /usr/include/string.h
./include/sender.o: /usr/include/unistd.h /usr/include/bits/posix_opt.h
./include/sender.o: /usr/include/bits/confname.h /usr/include/getopt.h
./include/sender.o: ./include/path.h ./include/rreq.h /usr/include/stdlib.h
./include/sender.o: /usr/include/alloca.h ./include/debug.h
./include/channel.o: ./include/dvmrp.h /usr/include/unistd.h
./include/channel.o: /usr/include/features.h /usr/include/sys/cdefs.h
./include/channel.o: /usr/include/gnu/stubs.h /usr/include/bits/posix_opt.h
./include/channel.o: /usr/include/bits/types.h
./include/channel.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/channel.o: /usr/include/bits/confname.h /usr/include/getopt.h
./include/channel.o: ./include/time.h ./include/Common.h ./include/debug.h
./include/channel.o: ./rip/ripvars.h ./include/API.h /usr/include/sys/types.h
./include/channel.o: /usr/include/endian.h /usr/include/bits/endian.h
./include/channel.o: /usr/include/sys/select.h /usr/include/bits/select.h
./include/channel.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
./include/channel.o: ./include/ip.h /usr/include/math.h
./include/channel.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
./include/channel.o: /usr/include/bits/mathcalls.h
./include/channel.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./include/channel.o: /usr/include/assert.h ./include/messages.h
./include/channel.o: /usr/include/stdio.h
./include/channel.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./include/channel.o: /usr/include/libio.h /usr/include/_G_config.h
./include/channel.o: /usr/include/bits/stdio_lim.h ./include/path.h
./include/channel.o: /usr/include/string.h ./include/clue.h ./include/rreq.h
./include/channel.o: /usr/include/stdlib.h /usr/include/alloca.h
./include/channel.o: ./include/red.h
./include/tcp_fsm.o: ./include/tcp.h
./include/tcp_proto.o: ./include/API.h /usr/include/sys/types.h
./include/tcp_proto.o: /usr/include/features.h /usr/include/sys/cdefs.h
./include/tcp_proto.o: /usr/include/gnu/stubs.h /usr/include/bits/types.h
./include/tcp_proto.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/tcp_proto.o: ./include/time.h /usr/include/endian.h
./include/tcp_proto.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./include/tcp_proto.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./include/tcp_proto.o: /usr/include/sys/sysmacros.h ./include/ip.h
./include/tcp_proto.o: ./include/Common.h ./include/in_pcb.h ./include/tcp.h
./include/tcp_proto.o: ./include/tcpip.h ./include/tcp_sim.h
./include/tcp_proto.o: /usr/include/unistd.h /usr/include/bits/posix_opt.h
./include/tcp_proto.o: /usr/include/bits/confname.h /usr/include/getopt.h
./include/tcp_proto.o: ./include/tcp_var.h ./include/tcp_seq.h
./include/tcp_proto.o: ./include/tcp_timer.h
./include/clue.o: /usr/include/stdio.h /usr/include/features.h
./include/clue.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/clue.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/clue.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./include/clue.o: /usr/include/bits/types.h /usr/include/libio.h
./include/clue.o: /usr/include/_G_config.h /usr/include/bits/stdio_lim.h
./include/clue.o: /usr/include/math.h /usr/include/bits/huge_val.h
./include/clue.o: /usr/include/bits/mathdef.h /usr/include/bits/mathcalls.h
./include/clue.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./include/clue.o: ./include/ip.h /usr/include/sys/types.h ./include/time.h
./include/clue.o: /usr/include/endian.h /usr/include/bits/endian.h
./include/clue.o: /usr/include/sys/select.h /usr/include/bits/select.h
./include/clue.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
./include/clue.o: ./include/messages.h ./include/API.h ./include/Common.h
./include/config.o: /usr/include/sys/param.h /usr/include/limits.h
./include/config.o: /usr/include/features.h /usr/include/sys/cdefs.h
./include/config.o: /usr/include/gnu/stubs.h /usr/include/bits/posix1_lim.h
./include/config.o: /usr/include/bits/local_lim.h /usr/include/linux/limits.h
./include/config.o: /usr/include/bits/posix2_lim.h /usr/include/linux/param.h
./include/config.o: /usr/include/asm/param.h /usr/include/sys/types.h
./include/config.o: /usr/include/bits/types.h
./include/config.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/config.o: ./include/time.h /usr/include/endian.h
./include/config.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./include/config.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./include/config.o: /usr/include/sys/sysmacros.h
./include/tcp_sim.o: ./include/API.h /usr/include/sys/types.h
./include/tcp_sim.o: /usr/include/features.h /usr/include/sys/cdefs.h
./include/tcp_sim.o: /usr/include/gnu/stubs.h /usr/include/bits/types.h
./include/tcp_sim.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/tcp_sim.o: ./include/time.h /usr/include/endian.h
./include/tcp_sim.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./include/tcp_sim.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./include/tcp_sim.o: /usr/include/sys/sysmacros.h ./include/ip.h
./include/tcp_sim.o: ./include/Common.h /usr/include/unistd.h
./include/tcp_sim.o: /usr/include/bits/posix_opt.h
./include/tcp_sim.o: /usr/include/bits/confname.h /usr/include/getopt.h
./include/driver.o: /usr/include/math.h /usr/include/features.h
./include/driver.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/driver.o: /usr/include/bits/huge_val.h /usr/include/bits/mathdef.h
./include/driver.o: /usr/include/bits/mathcalls.h
./include/driver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/float.h
./include/driver.o: ./include/debug.h ./include/API.h
./include/driver.o: /usr/include/sys/types.h /usr/include/bits/types.h
./include/driver.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/driver.o: ./include/time.h /usr/include/endian.h
./include/driver.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./include/driver.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./include/driver.o: /usr/include/sys/sysmacros.h ./include/ip.h
./include/driver.o: ./include/Common.h
./include/tcp_var.o: ./include/tcp.h ./include/in_pcb.h ./include/tcpip.h
./include/tcp_var.o: ./include/tcp_seq.h ./include/tcp_timer.h
./include/dvmrp.o: /usr/include/unistd.h /usr/include/features.h
./include/dvmrp.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/dvmrp.o: /usr/include/bits/posix_opt.h /usr/include/bits/types.h
./include/dvmrp.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/dvmrp.o: /usr/include/bits/confname.h /usr/include/getopt.h
./include/dvmrp.o: ./include/time.h ./include/Common.h ./include/debug.h
./include/dvmrp.o: ./rip/ripvars.h ./include/API.h /usr/include/sys/types.h
./include/dvmrp.o: /usr/include/endian.h /usr/include/bits/endian.h
./include/dvmrp.o: /usr/include/sys/select.h /usr/include/bits/select.h
./include/dvmrp.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
./include/dvmrp.o: ./include/ip.h
./include/tcp_app.o: ./include/API.h /usr/include/sys/types.h
./include/tcp_app.o: /usr/include/features.h /usr/include/sys/cdefs.h
./include/tcp_app.o: /usr/include/gnu/stubs.h /usr/include/bits/types.h
./include/tcp_app.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/tcp_app.o: ./include/time.h /usr/include/endian.h
./include/tcp_app.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./include/tcp_app.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./include/tcp_app.o: /usr/include/sys/sysmacros.h ./include/ip.h
./include/tcp_app.o: ./include/Common.h /usr/include/unistd.h
./include/tcp_app.o: /usr/include/bits/posix_opt.h
./include/tcp_app.o: /usr/include/bits/confname.h /usr/include/getopt.h
./include/rreq.o: /usr/include/string.h /usr/include/features.h
./include/rreq.o: /usr/include/sys/cdefs.h /usr/include/gnu/stubs.h
./include/rreq.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./include/rreq.o: /usr/include/stdlib.h /usr/include/sys/types.h
./include/rreq.o: /usr/include/bits/types.h ./include/time.h
./include/rreq.o: /usr/include/endian.h /usr/include/bits/endian.h
./include/rreq.o: /usr/include/sys/select.h /usr/include/bits/select.h
./include/rreq.o: /usr/include/bits/sigset.h /usr/include/sys/sysmacros.h
./include/rreq.o: /usr/include/alloca.h ./include/API.h ./include/ip.h
./include/rreq.o: ./include/Common.h ./include/debug.h ./include/messages.h
./include/rreq.o: /usr/include/stdio.h
./include/rreq.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./include/rreq.o: /usr/include/libio.h /usr/include/_G_config.h
./include/rreq.o: /usr/include/bits/stdio_lim.h /usr/include/unistd.h
./include/rreq.o: /usr/include/bits/posix_opt.h /usr/include/bits/confname.h
./include/rreq.o: /usr/include/getopt.h
./rip/bellmanford.o: rip/ripvars.h
./bgp/bgp.o: include/dvmrp.h include/API.h
./incoming/ia.o: ./rip/ripvars.h ./include/API.h /usr/include/sys/types.h
./incoming/ia.o: /usr/include/features.h /usr/include/sys/cdefs.h
./incoming/ia.o: /usr/include/gnu/stubs.h /usr/include/bits/types.h
./incoming/ia.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stddef.h
./incoming/ia.o: ./include/time.h /usr/include/endian.h
./incoming/ia.o: /usr/include/bits/endian.h /usr/include/sys/select.h
./incoming/ia.o: /usr/include/bits/select.h /usr/include/bits/sigset.h
./incoming/ia.o: /usr/include/sys/sysmacros.h ./include/ip.h
./incoming/ia.o: ./include/Common.h incoming/iavars.h /usr/include/stdio.h
./incoming/ia.o: /usr/lib/gcc-lib/i386-redhat-linux/egcs-2.91.66/include/stdarg.h
./incoming/ia.o: /usr/include/libio.h /usr/include/_G_config.h
./incoming/ia.o: /usr/include/bits/stdio_lim.h
