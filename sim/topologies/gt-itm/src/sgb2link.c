/* $Id: sgb2link.c,v 1.1 2001/04/04 21:59:30 sunshine Exp $
 *
 *  sgb2link.c -- converter from sgb format to alternative format
 *                required by simulation. 
 *
 *  Alternative format:
 *
 *  V2
 *  groups:
 *  domains:
 *  nodes:
 *  irouters:,,,
 *   ....
 *  brouters:,,,
 *  ...
 *  senders-receivers pairs
 *   ....
 *   
 *   EDGES (from-node to-node length a b):
 *   <from-node> <to-node> <length> [all integer utility fields]
 *   ....
 *
 */

#include <stdio.h>
#include <stdlib.h>
#include <strings.h>
#include "gb_graph.h"
#include "gb_save.h"
#include "geog.h"

#define XCORD 800
#define YCORD 800

void sgb2flat(FILE * fout, Graph * g, int hostNumber);
void sgb2ts(FILE * fout, Graph * g, int hostNumber);

main(argc,argv)
    int argc;
    char *argv[];
{
    Graph *g;
    FILE *fopen(), *fout;
    char * outfile;
    char ** endstr = (char**) malloc(sizeof(char*));
    int hostNumber; /* the number of hosts attached */

    if ((argc < 2)||(argc > 3)) {
	    printf("sgb2link <sgbfile> [-hostNumber]\n\n");
	    return;
    }
    if (argc==2)
      hostNumber = 10; /* if user does not specify the hostnumber,
			  set it to be default */
    else{
      if ( argv[2][0]!='-'){
	printf("Invalid parameter.\n\n");
	return;
      }
 
      hostNumber = (int)strtol(argv[2]+1,endstr, 10);
      if((argv[2][1]!='\0')&&(**endstr!='\0')){
	printf("Invalid parameter.\n\n");
	return;
      }
    }
  
    /* create output file */
    outfile = (char *)malloc(strlen(argv[1])-2);
    strncpy(outfile, argv[1], strlen(argv[1])-3);
    fout = fopen(outfile,"w");

    /* processing begin */
    g = restore_graph(argv[1]);
    if (g == NULL) {
      printf("%s does not contain a correct SGB graph\n",argv[1]);
      fclose(fout);
      return;
    }
    
    srand(rand());
    if (strstr(g->id,"geo")!=NULL)
      sgb2flat(fout,g,hostNumber);
    else if(strstr(g->id, "transtub")!=NULL)
            sgb2ts(fout,g,hostNumber);

    fclose(fout);
}	


void sgb2flat(FILE * fout, Graph * g, int hostNumber)
{
    Vertex * v;
    Arc * a;
    int i, j, k;
    int sender_type;

    /* write informaiton into output file */
    fprintf(fout, "V2\n");
    fprintf(fout, "groups: 0\n");
    fprintf(fout, "domains: 1\n");
    fprintf(fout, "nodes: %d\n", g->n + hostNumber);
    
    /* write irouters into output file */
    for(i=0; i< g->n; i++){
      fprintf(fout, "irouter:S,0,%d,%d\n", rand()%XCORD, rand()%YCORD);
    }
    
    /* create senders and recievers, which totally are hostNumber*/
    for (i = 0; i< hostNumber; i+=(j+1)){
      j = rand()%4 + 1; /* this sender has 1-5 
			   radnomly receivers */
      if((i+j+1)>hostNumber)
	j = hostNumber - i - 1;
      else if ( (hostNumber-(i+j+1)) == 1)
	     j = j+1;

	fprintf(fout, "sender:0,udp");

	fprintf(fout, ",%d", j); // the number of receivers
	for(k = g->n+i; k< g->n+i+j; k++)
	  fprintf(fout,",%d",k+1);

	//if ( rand()%2 == 0)
	  fprintf(fout, ",exp,be,");
	//else
	//  fprintf(fout, ",pareto,be,");
	fprintf(fout,"%d,%d,%d,1.2,%d,1.1,1.0,0.0,%d,%d,start:0,0,0\n",rand()%1000,rand()%100+10,rand()%1000+100,rand()%100+10,rand()%XCORD,rand()%YCORD);
  
        /*write the correspondence recievers */
      for(k=0;k<j;k++)
	fprintf(fout,"receiver:0,udp,-1,false,%d,%d\n",
	           rand()%XCORD,rand()%YCORD);

    }

    // write numlink to output file		
    fprintf(fout,"numlinks:%d\n", g->m/2+hostNumber);
    // write links to output file as the following format:
    // node1,node2,length,latency,bandwidth,specification of RED
    for (v = g->vertices,i=0; i < g->n; i++,v++) 
	for (a = v->arcs; a != NULL; a = a->next) {
		j = a->tip - g->vertices;
		if (j > i) {
		    fprintf(fout,"link:%d,%d,%d,20,250000,red:0,200,200",i,j,a->len);
	            fprintf(fout,"\n");
		}
   	}
    //randomly select routers to be attached
    for(k = 0; k < hostNumber; k++){
      fprintf(fout,"link:%d,%d,%d,20,250000,red:0,200,200\n", k+g->n, 
	      rand()%g->n, rand()%10);
    }

}


void sgb2ts(FILE * fout, Graph * g, int hostNumber)
{
    int i, j, k;
    Vertex *v, vertex;
    Arc *a;
    char ** endstr = (char**) malloc(sizeof(char*));
    int trandomains = 0, node_per_trans = 0, stub_per_trans = 0;
    int ndomains = 0, domain_id = 0, first_stub_node = 1, first_trans_node = 1;
    char * tnode_id = (char*)malloc(15);
    int sender_type, srdomain;
    int * domainMap; //record each node's domain id

    domainMap = (int *)malloc(sizeof(int)*(g->n+hostNumber));
    for(i = 0; i < (g->n+hostNumber); i++)
      domainMap[i] = -1;

    /* write general informaiton into output file */
    fprintf(fout, "V2\n");
    fprintf(fout, "groups: 0\n");
   
    /* find out the number of stub domains. */
    stub_per_trans = atoi(strchr(g->id,',')+1);
    trandomains = atoi(strchr(g->id, '{')+1);
    node_per_trans = atoi(strchr(strchr(g->id,'{')+1,'{')+1);
    ndomains = stub_per_trans*trandomains*node_per_trans+trandomains;
    fprintf(fout, "domains: %d\n", ndomains);

    fprintf(fout, "nodes: %d\n", g->n + hostNumber);
    
    /* write routers into output file */

    domain_id = 0;
    for(i=0; i< g->n; i++){
      vertex = g->vertices[i];
      if(vertex.name[0]=='T'){ /* transit domain nodes, convert to Border router*/
	fprintf(fout, "brouter:T,");
	if((first_stub_node==0)&&(first_trans_node==1)){
	  domain_id++;
	  first_stub_node=1;
	  first_trans_node=0;
	}

	fprintf(fout, "%d,%d,%d\n", domain_id, rand()%XCORD, rand()%YCORD);
	domainMap[i] = domain_id;

      }
      else{ /* handle stub domain nodes */
	/* if this stub node has a link with one trans node, consider it to be brouter. */

	for(a = vertex.arcs; a!=NULL; a = a->next){
	  if(a->tip->name[0]=='T'){
	    fprintf(fout, "brouter:S,");
	    break;
	  }
	}
	if(a==NULL) fprintf(fout, "irouter:S,");

	if(first_stub_node==1){ /* first stub node */
	  domain_id = domain_id + 1;
	  strncpy(tnode_id, vertex.name, rindex(vertex.name, '.')-vertex.name);
	  tnode_id[rindex(vertex.name, '.')-vertex.name] = '\0';
	  first_stub_node = 0;
	  first_trans_node = 1;
	}
	else{
	  if(strncmp(tnode_id, vertex.name, rindex(vertex.name, '.')-vertex.name)!=0){
	    domain_id = domain_id + 1;
	    strncpy(tnode_id, vertex.name, rindex(vertex.name, '.')-vertex.name);
	    tnode_id[rindex(vertex.name, '.')-vertex.name] = '\0';
	  }
	}
	fprintf(fout, "%d,%d,%d\n", domain_id, rand()%XCORD, rand()%YCORD);

	domainMap[i] = domain_id;
      }

    }
    
    //srand(200);
    /* create senders and recievers, which totally are hostNumber*/
    for (i = 0; i< hostNumber; i+=(j+1)){
      j = rand()%4 + 1; /* this sender has 1-5 
			   randomly receivers */
      if((i+j+1)>hostNumber)
	j = hostNumber - i - 1;
      else if ( (hostNumber-(i+j+1)) == 1)
	     j = j+1;
      
      sender_type = rand()%2;
      srdomain = rand()%ndomains;
      domainMap[i+g->n] = srdomain;
  /*    if ( sender_type == 0)
	fprintf(fout,"sender:%d,tcp", srdomain);
      else */
	fprintf(fout,"sender:%d,udp", srdomain);

	fprintf(fout, ",%d", j); //the number of receivers
      for(k = g->n+i; k< g->n+i+j; k++)
       fprintf(fout,",%d",k+1);


     // if ( sender_type == 0){ 
	/*TCP sender*/  
/*	fprintf(fout, ",%d,",j);
	if ( rand()%2 == 0)
	  fprintf(fout, "ftp,");
	else
	  fprintf(fout, "telnet,");
	fprintf(fout, "be,%d,%d,start:500,100,0\n",rand()%XCORD,rand()%YCORD);
*/
      /*write the correspondence recievers */
  /*     for(k=0;k<j;k++){
	srdomain = rand()%ndomains;
	fprintf(fout,"receiver:%d,tcp,-1,false,%d,%d\n",
	        srdomain,rand()%XCORD,rand()%YCORD);
        domainMap[i+g->n+k+1] = srdomain;
       }
    }
*/
    //  if ( sender_type == 1){ 
	/* UDP sender */ 
	//if ( rand()%2 == 0)
	  fprintf(fout, ",exp,be,");
	//else
	//  fprintf(fout, ",pareto,be,");
	fprintf(fout,"%d,%d,%d,1.2,%d,1.1,1.0,0.0,%d,%d,start:0,0,0\n",rand()%1000,rand()%100+10,rand()%1000+100,rand()%100+10,rand()%XCORD,rand()%YCORD);
  
        /*write the correspondence recievers */
	for(k=0;k<j;k++){
	  srdomain = rand()%ndomains;
	  fprintf(fout,"receiver:%d,udp,-1,false,%d,%d\n",
	          srdomain, rand()%XCORD,rand()%YCORD);
	  domainMap[i+g->n+k+1] = srdomain;
	}
  //    }
    }

    // write numlink to output file		
    fprintf(fout,"numlinks:%d\n", g->m/2+hostNumber);
    // write links to output file as the following format:
    // node1,node2,length,latency,bandwidth,specification of RED
    for (v = g->vertices,i=0; i < g->n; i++,v++) 
	for (a = v->arcs; a != NULL; a = a->next) {
		j = a->tip - g->vertices;
		if (j > i) {
		    fprintf(fout,"link:%d,%d,%d,20,250000,red:0,200,200",i,j,a->len);
	            fprintf(fout,"\n");
		}
   	}
    //randomly select routers to be attached
    // Notice: for each sender and receivers, select the same domain routers
    for(k = 0; k<hostNumber; k++){
      for(i = 0; i< g->n; i++)
	if(domainMap[i]==domainMap[k+g->n]){
	  j = i;
	  for(;domainMap[j]==domainMap[k+g->n];j++);
	  break;
	}
      fprintf(fout,"link:%d,%d,%d,20,250000,red:0,200,200\n", k+g->n, 
	      rand()%(j-i)+i, rand()%10);

    }
}







