// SPDX-FileCopyrightText: 2014 Istituto Nazionale di Fisica Nucleare
//
// SPDX-License-Identifier: Apache-2.0

package org.italiangrid.storm.webdav.checksum;

import com.google.common.io.CountingOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.zip.Adler32;
import java.util.zip.CheckedOutputStream;
import org.italiangrid.storm.webdav.tpc.utils.Countable;
import org.italiangrid.storm.webdav.utils.ChecksumHelper;

public class Adler32ChecksumOutputStream extends CheckedOutputStream implements Countable {

  final CountingOutputStream delegate;

  final Path path;

  final boolean disableChecksum;

  public Adler32ChecksumOutputStream(CountingOutputStream out, Path path) {
    this(out, path, false);
  }

  public Adler32ChecksumOutputStream(CountingOutputStream out, Path path, boolean disableChecksum) {
    super(out, new Adler32());
    delegate = out;
    this.path = path;
    this.disableChecksum = disableChecksum;
  }

  @Override
  public void write(int b) throws IOException {
    if (disableChecksum) {
      delegate.write(b);
    } else {
      super.write(b);
    }
  }

  @Override
  public void write(byte[] b, int off, int len) throws IOException {
    if (disableChecksum) {
      delegate.write(b, off, len);
    } else {
      super.write(b, off, len);
    }
  }

  public String getChecksumValue() {
    return ChecksumHelper.addLeadingZero(
        Long.toHexString(getChecksum().getValue()), ChecksumHelper.ADLER32_CHECKSUM_LENGTH);
  }

  public long getCount() {
    return delegate.getCount();
  }

  public Path getPath() {
    return path;
  }
}
