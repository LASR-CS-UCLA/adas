/* -*-  Mode:C++; c-basic-offset:2; tab-width:2; indent-tabs-mode:t -*- */

#ifndef __UTIL_H
#define __UTIL_H

#include <assert.h>

#define FAIL 0

#define ASSERT(assertCheck, errorString) \
if (!(assertCheck)) \
{ fprintf(stderr, errorString); \
assert(assertCheck);\
}

#endif

