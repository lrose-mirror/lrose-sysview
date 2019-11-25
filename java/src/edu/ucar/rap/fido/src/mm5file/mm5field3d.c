/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:15 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5field3d.c
 *
 *
 *
 *  $Id: mm5field3d.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */


#include <assert.h>
#include <stdio.h>
#include <string.h>
#include <stdlib.h>
#include <unistd.h>

#include <mm5byteswap.h>
#include <mm5file.h>


/*
 *  Reads a three-dimensional field from a MM5 output file, and stores
 *  it into the MM5DataFile structure (at the location of the current
 *  field.)
 *
 *  Returns 1 if successful, otherwise returns 0.
 */
int MM5ReadField3D(MM5DataFile *mm5file)
{
  float ***data;
  int len;
  int numbytes;
  int s;
  MM5SubHeader *subheader;

  assert(mm5file != NULL && mm5file->mm5_subheader != NULL);

  subheader = mm5file->mm5_subheader;
  len = subheader->endindex[0] * subheader->endindex[1] *
    subheader->endindex[2] * subheader->endindex[3];
  numbytes = len * sizeof(float);

  data = (float ***) malloc(numbytes);

  if (!data) {
    mm5error = MM5_ERROR_MALLOC;
    return 0;
  }

  //  Skip 8 bytes of junk
  MM5SkipBytes(mm5file, 8);

  //  Read the data
  s = read(mm5file->mm5_fd, data, numbytes);

  if (s == 0) {
    mm5error = MM5_EOF;
    return 0;
  } else if (s != numbytes) {
    mm5error = MM5_ERROR_READ;
    free(data);
    return 0;
  }

  //  Byte swap if necessary
  if (mm5file->byteswap) {
    MM5ByteSwapArray32((void *)data, numbytes);
  }

  //  Save the field data
  MM5StoreField(mm5file, (void *)data);

  return 1;
}


