/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:59 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5bigheader.c
 *
 *
 *  $Id: mm5bigheader.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <assert.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>

#include <mm5file.h>
#include <mm5byteswap.h>

/*
 *  Read the MM5 V3 big header.
 *
 *  Returns the Big Header if successful, otherwise returns NULL and sets
 *  mm5error.
 */
MM5BigHeader *MM5ReadBigHeader(MM5DataFile *mm5file)
{
  int s;

  assert(mm5file != NULL);
  
  //  Allocate big header space if needed
  if (mm5file->mm5_bigheader == NULL) {
    mm5file->mm5_bigheader = (MM5BigHeader *)malloc(sizeof(MM5BigHeader));
    if (!mm5file->mm5_bigheader) {
      mm5error = MM5_ERROR_MALLOC;
      return NULL;
    }
  }

  //  Read the big header
  s = read(mm5file->mm5_fd, mm5file->mm5_bigheader, MM5_BIG_HEADER_SIZE);

  if (s == 0) {
    mm5error = MM5_EOF;
    return NULL;
  } else if (s != MM5_BIG_HEADER_SIZE) {
    mm5error = MM5_ERROR_READ;
    free(mm5file->mm5_bigheader);
    mm5file->mm5_bigheader = NULL;
    return NULL;
  }

  //  Byte swap if necessary
  if (mm5file->byteswap) {
    MM5ByteSwapArray32((void *)mm5file->mm5_bigheader->bhi,
		       sizeof(mm5file->mm5_bigheader->bhi));
    MM5ByteSwapArray32((void *)mm5file->mm5_bigheader->bhr,
    		       sizeof(mm5file->mm5_bigheader->bhr));
  }
    
  
  return mm5file->mm5_bigheader;
}




