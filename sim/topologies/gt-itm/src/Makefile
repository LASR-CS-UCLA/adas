#
# Makefile for Internetwork Topology Models
#

# $Id: Makefile,v 1.1 2001/04/04 21:59:30 sunshine Exp $

# Note: If you are using Solaris, you MUST edit the Makefile to 
#       uncomment the two Solaris lines below, and comment the SunOS line.
# 
# For Solaris: uncomment the next two lines
#SYS = -DSYSV
#LIBS = -lm -lgb5

# For SunOS: uncomment the next line
LIBS = -lm -lgb
 

IDIR = ../include
LDIR = ../lib
BDIR = ../bin

CFLAGS = -I$(IDIR) -L$(LDIR) $(SYS)
CC = gcc 

GO = itm.o geog.o ts.o dfs.o
CO = sgb2alt.o 
EO = edriver.o eval.o
MO = sgb2link.o

HEADERS = $(IDIR)/geog.h $(IDIR)/gb_graph.h $(IDIR)/gb_flip.h \
	  $(IDIR)/gb_save.h $(IDIR)/gb_dijk.h $(IDIR)/eval.h

#GH = $(IDIR)/geog.h $(IDIR)/gb_graph.h $(IDIR)/gb_flip.h
#CH = $(IDIR)/geog.h $(IDIR)/gb_graph.h $(IDIR)/gb_save.h
#EH = $(IDIR)/gb_graph.h $(IDIR)/gb_save.h $(IDIR)/gb_dijk.h \
     $(IDIR)/eval.h


all:	itm sgb2alt edriver sgb2link

itm:	$(GO) $(HEADERS)
	$(CC) $(CFLAGS) -o $(BDIR)/itm $(GO) $(LIBS)

#itm.o:	$(GH)

#geog.o: $(GH)

#ts.o: $(GH)	

#dfs.o: $(GH)


sgb2alt: $(CO) $(HEADERS)
	$(CC) $(CFLAGS) -o $(BDIR)/sgb2alt $(CO) $(LIBS) 

#sgb2alt.o: $(CH)


edriver: $(EO) $(HEADERS)
	$(CC) $(CFLAGS) -o $(BDIR)/edriver $(EO) $(LIBS)

#edriver.o: $(EH)

#eval.o: $(IDIR)/gb_graph.h $(IDIR)/gb_dijk.h $(IDIR)/eval.h

#sgb2link.o: $(CH)

sgb2link: $(MO) $(HEADERS)
	$(CC) $(CFLAGS) -o $(BDIR)/sgb2link $(MO) $(LIBS)

clean:  
	\rm -f *.o

veryclean:  clean
	\rm -f $(BDIR)/*

