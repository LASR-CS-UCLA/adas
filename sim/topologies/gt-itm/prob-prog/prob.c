/***************************************************************\
* FILE: prob.c                                                  *
* PROGRAMMERS: Thomas Christol                                  *
*              Tony Sun                                         *
*              Lap Trac                                         *
* DESCRIPTION: This program automates the creation of .top      *
*              files by asking a few questions then calculating *
*              alpha (prob. that a link exists between two      *
*              nodes) and then running itm and sgb2link.  It    *
*              then renames the file to a standard naming       *
*              format as follows:                               *
*                                                               *
*       [ts/geo]-[# of total nodes]-[graph #]-[random seed].top *
*                                                               *
\***************************************************************/
#include <stdio.h>
#include <stdlib.h>
#include <time.h>


#define GEO 1
#define TS  2

#define SCALE 10
#define RANDOM 3
#define EDGE_METHOD RANDOM


char * itoa(int, char *);
double calc_alpha(int, int);


int main(int argc, char *argv[])
{
	char graph_name[5];
	int graph_type;

	int num_graphs;
	int num_stub_per_transit;
	int num_extra_ts_edges;
	int num_extra_ss_edges;
	int num_transit_domains;
	int num_transit_nodes;
	int num_links_per_node_transit;
	int num_stub_nodes;
	int num_links_per_node_stub;
	double alpha_transit;
	double alpha_stub;
	
	char file_name[100];
	char temp[25];
	FILE *file_ptr;
	
	time_t current_time;
	long rand_seed;
	int pid;
	int i;
	
	
	/* get random seed */
	srand(time(&current_time));

	/* get graph data */
	printf("Enter graph type: ");
	scanf("%s", graph_name);

	/* ask questions based on type of graph desired */
	if(!strcmp(graph_name, "geo"))
	{
		graph_type = GEO;

		/* ask geo parameter questions */
		printf("Enter the number of graphs: ");
		scanf("%d", &num_graphs);
		printf("Enter the total number of nodes: ");
		scanf("%d", &num_stub_nodes);
		printf("Enter the avg number of links per node: ");
		scanf("%d", &num_links_per_node_stub);

		/* calculate alpha */
		alpha_stub = calc_alpha(num_stub_nodes, 
			                    num_links_per_node_stub);
	}
	else if(!strcmp(graph_name, "ts"))
	{
		graph_type = TS;

		/* ask ts parameter questions */
		printf("Enter the number of graphs: ");
		scanf("%d", &num_graphs);
		printf("Enter the number of stub domains per transit node: ");
		scanf("%d", &num_stub_per_transit);
		printf("Enter the number of extra transit-stub edges: ");
		scanf("%d", &num_extra_ts_edges);
		printf("Enter the number of extra stub-stub edges: ");
		scanf("%d", &num_extra_ss_edges);
		printf("Enter the number of transit domains: ");
		scanf("%d", &num_transit_domains);
		printf("Enter the avg number of nodes in the transit domain: ");
		scanf("%d", &num_transit_nodes);
		printf("Enter the avg number of links per node in transit domain: ");
		scanf("%d", &num_links_per_node_transit);
		printf("Enter the avg number of nodes in the stub domain: ");
		scanf("%d", &num_stub_nodes);
		printf("Enter the avg number of links per node in stub domain: ");
		scanf("%d", &num_links_per_node_stub);

		/* calculate alpha for both stub and transit domains */
		alpha_transit = calc_alpha(num_transit_nodes, 
			                       num_links_per_node_transit);
		alpha_stub = calc_alpha(num_stub_nodes, 
			                    num_links_per_node_stub);
	}
	else
	{
		printf("ERROR: invalid graph type\n");
		exit(0);
	}

	/* create each individual .top file */
	for(i = 0; i < num_graphs; i++)
	{
		/* get an initial random seed */
		rand_seed = (rand() % 300);

		/* open a gt-model file */
		file_ptr = fopen("topology", "w");
		/* fill the file */
		if(graph_type == GEO)
		{
			fprintf(file_ptr, "geo 1 ");
			fprintf(file_ptr, "%ul", rand_seed);
			fprintf(file_ptr, "\n");

			fprintf(file_ptr, "%d ", num_stub_nodes);
			fprintf(file_ptr, "%d ", SCALE);
			fprintf(file_ptr, "%d ", EDGE_METHOD);
			fprintf(file_ptr, "%f", alpha_stub);
			fprintf(file_ptr, "\n");		
		}
		else if(graph_type == TS)
		{
			fprintf(file_ptr, "ts 1 ");
			fprintf(file_ptr, "%ul", rand_seed);
			fprintf(file_ptr, "\n");

			fprintf(file_ptr, "%d ", num_stub_per_transit);
			fprintf(file_ptr, "%d ", num_extra_ts_edges);
			fprintf(file_ptr, "%d", num_extra_ss_edges);
			fprintf(file_ptr, "\n");

			fprintf(file_ptr, "%d ", num_transit_domains);
			fprintf(file_ptr, "%d ", 20);
			fprintf(file_ptr, "%d ", EDGE_METHOD);
			fprintf(file_ptr, "1.0");
			fprintf(file_ptr, "\n");

			fprintf(file_ptr, "%d ", num_transit_nodes);
			fprintf(file_ptr, "%d ", 20);
			fprintf(file_ptr, "%d ", EDGE_METHOD);
			fprintf(file_ptr, "%f", alpha_transit);
			fprintf(file_ptr, "\n");

			fprintf(file_ptr, "%d ", num_stub_nodes);
			fprintf(file_ptr, "%d ", 10);
			fprintf(file_ptr, "%d ", EDGE_METHOD);
			fprintf(file_ptr, "%f", alpha_stub);
			fprintf(file_ptr, "\n");
		}
		fclose(file_ptr);


		/*=================================*/
		/* ITM                             */
		/*=================================*/
		pid = fork();
		if (pid == 0)
		{
			char *args[3];

			args[0] = malloc(sizeof("itm"));
			strcpy(args[0], "itm");
			args[1] = malloc(sizeof("topology"));
			strcpy(args[1], "topology");
			args[2] = NULL;
			execvp("itm", args);
			exit(0);
		}
		waitpid(pid, NULL, 0);

		/*================================*/
		/* SGB2LINK                       */
		/*================================*/
		pid = fork();
		if (pid == 0)
		{
			char *args[3];

			args[0] = malloc(sizeof("sgb2link"));
			strcpy(args[0], "sgb2link");
			args[1] = malloc(sizeof("topology-0.gb"));
			strcpy(args[1], "topology-0.gb");
			args[2] = NULL;
			execvp("sgb2link", args);
			exit(0);
		}
		waitpid(pid, NULL, 0);
	
		/*===============================*/
		/* RENAME THE FILE               */
		/*===============================*/
		/* create the file name */
		if(graph_type == GEO)
		{
			strcpy(file_name, "geo-");
			strcat(file_name, itoa(num_stub_nodes, temp));

		}
		else if(graph_type == TS)
		{
			int num_total_nodes;

			num_total_nodes = (num_transit_domains * 
				  	   num_transit_nodes) *
					  (1 + 
					   num_stub_per_transit *
					   num_stub_nodes);
			strcpy(file_name, "ts-");
			strcat(file_name, itoa(num_total_nodes, temp));
		}
		strcat(file_name, "-");
		strcat(file_name, itoa(i, temp));
		strcat(file_name, "-");
		strcat(file_name, itoa(rand_seed, temp));
		strcat(file_name, ".top");	
		printf("%s\n", file_name);

		rename("topology-0", file_name);	
		unlink("topology");
		unlink("topology-0.gb");
	}
	return 0;
}

/*
 * FUNCTION: ITOA
 * DESCRIPTION: converts an integer to a string containing 
 *              the integer
 */
char * itoa(int number, char *num_array)
{
	int i = 0;
	int j = 0;
	char temp;

	if(number == 0)
	{
		num_array[i++] = '0';
		num_array[i++] = '\0';
		return num_array;
	}
	
	/* turn the least significant digit into a char */
	while(number >= 1)
	{
		num_array[i] = (number % 10) + '0';
		i++;
		number /= 10;
	}
	
	num_array[i--] = '\0';	

	/* flip the array around */
	while( j < i)
	{
		temp = num_array[i];
		num_array[i] = num_array[j];
		num_array[j] = temp;
		j++;
		i--;
	}
	
	return num_array;
}

/*
 * FUNCTION: CALC_ALPHA
 * DESCRIPTION: calculates the alpha of a graph which
 *              is the probability that a link exists 
 *              between two nodes
 */
double calc_alpha(int num_nodes, int num_links_per_node)
{
	int num_links;
	int num_req_links;
	double alpha;

	/* calculate alpha */
	num_links = (num_nodes) * (num_nodes - 1) / 2;
	num_req_links = (num_nodes * num_links_per_node) / 2;
	alpha = (double)num_req_links / (double)num_links;

	return alpha;
}

