/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:21 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5file.c
 *
 *
 *
 *  $Id: mm5file.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <assert.h>


#include <mm5file.h>

/*
 *  Latest error.
 */
int mm5error = MM5_ERROR_NONE;

/*
 *  Error strings.
 */
char *mm5errstr[] = {
  "",
  "Error opening MM5 file.",
  "Could not allocate memory.",
  "Error reading MM5 file.",
  "Error in MM5 data.",
};


/*
 *  Debug flag
 */
int mm5debug = 0;



