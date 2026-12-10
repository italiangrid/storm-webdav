// SPDX-FileCopyrightText: 2014 Istituto Nazionale di Fisica Nucleare
//
// SPDX-License-Identifier: Apache-2.0

package org.italiangrid.storm.webdav.test.checksum;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.common.io.CountingOutputStream;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.italiangrid.storm.webdav.checksum.Adler32ChecksumInputStream;
import org.italiangrid.storm.webdav.checksum.Adler32ChecksumOutputStream;
import org.italiangrid.storm.webdav.utils.ChecksumHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChecksumHelperTest {

  private Adler32ChecksumInputStream cis;

  @BeforeEach
  void setup() throws IOException {

    String resourcePath = "storage/test/example";

    ClassLoader classLoader = getClass().getClassLoader();
    File testFile = new File(classLoader.getResource(resourcePath).getFile());

    String absolutePath = testFile.getAbsolutePath();

    assertTrue(absolutePath.endsWith("example"));

    cis =
        new Adler32ChecksumInputStream(
            new BufferedInputStream(Files.newInputStream(testFile.toPath())));

    byte[] buffer = new byte[8192];

    while (cis.read(buffer) != -1) {
      // do nothing, just read
    }
  }

  @AfterEach
  void cleanup() throws IOException {
    cis.close();
  }

  @Test
  void testGetChecksumValueFromFile() {

    String newChecksum = cis.getChecksumValue();
    String oldChecksum = Long.toHexString(cis.getChecksum().getValue());
    assertEquals(8, newChecksum.length());
    assertEquals("0bc002ed", newChecksum);
    assertEquals(7, oldChecksum.length());
    assertEquals("bc002ed", oldChecksum);
  }

  @Test
  void disabledOutputStreamCopiesWithoutUpdatingChecksum() throws IOException {
    byte[] payload = "test payload".getBytes(StandardCharsets.UTF_8);
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    Adler32ChecksumOutputStream stream =
        new Adler32ChecksumOutputStream(new CountingOutputStream(output), Path.of("test"), true);

    stream.write(payload[0]);
    stream.write(payload, 1, payload.length - 1);
    stream.close();

    assertEquals(payload.length, stream.getCount());
    assertEquals(1L, stream.getChecksum().getValue());
    assertArrayEquals(payload, output.toByteArray());
  }

  @Test
  void testChecksumHelperAddLeadingZero() {

    final String CHECKSUM_VALUE = "abcdefgh";
    assertEquals(CHECKSUM_VALUE, ChecksumHelper.addLeadingZero(CHECKSUM_VALUE, 8));
    assertEquals("0bcdefgh", ChecksumHelper.addLeadingZero(CHECKSUM_VALUE.substring(1), 8));
    assertEquals("00cdefgh", ChecksumHelper.addLeadingZero(CHECKSUM_VALUE.substring(2), 8));
    assertEquals("000defgh", ChecksumHelper.addLeadingZero(CHECKSUM_VALUE.substring(3), 8));
    assertEquals("0000efgh", ChecksumHelper.addLeadingZero(CHECKSUM_VALUE.substring(4), 8));
    assertEquals("00000fgh", ChecksumHelper.addLeadingZero(CHECKSUM_VALUE.substring(5), 8));
    assertEquals("000000gh", ChecksumHelper.addLeadingZero(CHECKSUM_VALUE.substring(6), 8));
    assertEquals("0000000h", ChecksumHelper.addLeadingZero(CHECKSUM_VALUE.substring(7), 8));
  }
}
