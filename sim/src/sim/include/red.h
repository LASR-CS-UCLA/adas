/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

// NRED parameters

#define NRED_SAMPLING_INTERVAL 0.008
#define NRED_SAMPLING_INTERVAL_TIMER 0

// normal red parameters
#define W_WEIGHT	512	// inverse of weight of EWMA (511/512)
				// q_weight = 0.00195

// red parameters for a slow link
#define W_WEIGHT_1	128	// inverse of weight of EWMA (127/128)
				// q_weight = 0.0078125

// red parameters for a very slow link (e.g., dialup)
#define W_WEIGHT_2	64	// inverse of weight of EWMA (63/64)
				// q_weight = 0.015625

// fixed-point uses 12-bit decimal places
#define FP_SHIFT	12	// fixed-point shift

// red parameters for drop probability
#define INV_P_MAX	10	// inverse of max drop probability
#define TH_MIN		5	// min threshold
#define TH_MAX		15	// max threshold

#define RED_LIMIT	60	// default max queue lenght

// weight table structure for idle time calibration
struct wtab {
  struct wtab *w_next;
  int w_weight;
  int w_param_max;
  int w_refcount;
  int w_tab[32];
};

typedef struct red {
  int red_pkttime; 		// average packet time in micro sec used for idle calibration
  int red_flags;		// red flags

  // red parameters
  int red_weight;		// weight for EWMA
  int red_inv_pmax;		// inverse of max drop probability
  int red_thmin;		// red min threshold
  int red_thmax;		// red max threshold

  // variables for internal use
  int red_wshift;		// log(red_weight)
  int red_thmin_s;		// th_min scaled by avgshift
  int red_thmax_s;		// th_max scaled by avgshift
  int red_probd;		// drop probability denominator
  int red_avg;		        // queue length average scaled by avgshift
  int red_count; 	  	// packet count since the last dropped/marked packet
  int red_idle;		        // queue was empty
  int red_old;		        // avg is above th_min
  struct wtab *red_wtab;	// weight table
  clocktype red_last;  	        // timestamp when the queue becomes idle
  struct flowvalve *red_flowvalve;// flowvalve state
  struct {
    long xmit_packets;
    long xmit_bytes;
    long drop_packets;
    long drop_bytes;
    long drop_forced;
    long drop_unforced;
    long marked_packets;
  } red_stats;
  // Parameters for NRED queues
  double avg;
  double gain;
  int pktdrop_ctr_;
  int cntr_init_;
  unsigned int total_drops_;
  unsigned int last_total_;
  // RunEstimator_Timer runestimator_timer_
  double dgain_;
  double cgain_;
  double cancel_thresh_;
  clocktype sampling_interval_;
  double drop_interval_;
  int drop_ceiling_;
} red_t;

// red drop types
#define DTYPE_NODROP	0	// no drop
#define DTYPE_FORCED	1	// a "forced" drop
#define DTYPE_EARLY	2	// an "unforced" (early) drop
