/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:28 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5close.c
 *
 *  Close the MM5 output file.
 *
 *  $Id: mm5close.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <assert.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h> 

#include <mm5file.h>


/*
 *   Close the MM5 Version 3 output file and release memory.
 */
void MM5CloseFile(MM5DataFile *mm5file)
{
  assert(mm5file != NULL);

  close(mm5file->mm5_fd);

  if (mm5file->mm5_filename)
    free(mm5file->mm5_filename);
  if (mm5file->mm5_bigheader)
    free(mm5file->mm5_bigheader);

  free(mm5file);
}


