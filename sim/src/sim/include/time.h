/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

// Time related constants
// The timer granularity (TU) is 0.1ms

// Conversion constants between time units

#define TU_SEC 		10000	// There are 10000 TUs in 1 sec
#define TU_MSEC 	10	// There are 10 TUs in 1 msec
#define USEC_TU 	100	// 1 usec is 100 TUs

#define PROP_DELAY 	(1*TU_MSEC) // link prop delay = 1ms

// Constants for PATH processing delays

#define	PATH_PROC_DELAY (1*TU_MSEC)
#define INNER_PATH_PROC_DELAY (1 * TU_MSEC)

// Constants for RESV processing delays

#define	RESV_PROC_DELAY 	(1*TU_MSEC) 	// delay for accept_resv()
#define INNER_RESV_PROC_DELAY 	(1*TU_MSEC)	// delay for flow_reservation()
#define INNER_RESV_PROC_DELAY2 	(1*TU_MSEC)	// delay for resv_refresh()

#define SENDER_DELAY 	(2 * TU_SEC)
#define RECEIVER_DELAY 	(1* TU_SEC)
#define INTRA_PATH_INTERVAL	(20 * TU_SEC)	// Constant interval of inntra-domain PATH messages
#define INTRA_ALLOC_INTERVAL (20 * TU_SEC)
#define INTER_ALLOC_INTERVAL (20 *TU_SEC)
#define INTER_MEAS_INTERVAL (20 * TU_SEC)	// S parameter in TIME_WINDOW
#define INTRA_MEAS_INTERVAL (1 * TU_SEC)  	// measurement interval for intradomain traffic

// Timeout for Intra Domain senders
#define ISENDER_TIMEOUT (3 * TU_SEC)

