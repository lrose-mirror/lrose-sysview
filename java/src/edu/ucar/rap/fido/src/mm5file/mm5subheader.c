/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:23 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5subheader.c
 *
 *
 *  $Id: mm5subheader.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <assert.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>

#include <mm5file.h>
#include <mm5byteswap.h>

/*
 *  Read an MM5 V3 Sub Header
 *
 *  Returns the Sub Header if successful, otherwise returns NULL
 *  and mm5error.
 */
MM5SubHeader *MM5ReadSubHeader(MM5DataFile *mm5file)
{
  int s;

  assert(mm5file != NULL);

  //  Allocate sub header space if needed
  if (mm5file->mm5_subheader == NULL) {
    mm5file->mm5_subheader = (MM5SubHeader *)malloc(sizeof(MM5SubHeader));
    if (!mm5file->mm5_subheader) {
      mm5error = MM5_ERROR_MALLOC;
      return NULL;
    }
  }

  //  Read the sub header
  s = read(mm5file->mm5_fd, mm5file->mm5_subheader, MM5_SUB_HEADER_SIZE);

  if (s == 0) {
    mm5error = MM5_EOF;
    return NULL;
  } else if (s != MM5_SUB_HEADER_SIZE) {
    mm5error = MM5_ERROR_READ;
    free(mm5file->mm5_subheader);
    mm5file->mm5_bigheader = NULL;
    return NULL;
  }

  //  Byte swap if necessary
  if (mm5file->byteswap) {
    MM5ByteSwap32((void *)&(mm5file->mm5_subheader->ndim));
    MM5ByteSwapArray32((void *)mm5file->mm5_subheader->startindex,
			MM5_SH_INDEX_SIZE * sizeof(int));
    MM5ByteSwapArray32((void *)mm5file->mm5_subheader->endindex,
			MM5_SH_INDEX_SIZE * sizeof(int));
    MM5ByteSwap32((void *)&(mm5file->mm5_subheader->xtime));
  }

  
  return mm5file->mm5_subheader;
}


