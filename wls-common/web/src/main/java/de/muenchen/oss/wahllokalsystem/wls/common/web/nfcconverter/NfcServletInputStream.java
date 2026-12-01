/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2026
 */
package de.muenchen.oss.wahllokalsystem.wls.common.web.nfcconverter;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;

/** ServletInputStream, der von einem Puffer ließt. */
public class NfcServletInputStream extends ServletInputStream {

  private final ByteArrayInputStream buffer;

  public NfcServletInputStream(final ByteArrayInputStream buffer) {
    super();
    this.buffer = buffer;
  }

  @Override
  public int read() throws IOException {
    return buffer.read();
  }

  @Override
  public boolean isFinished() {
    return buffer.available() == 0;
  }

  @Override
  public boolean isReady() {
    return true;
  }

  @Override
  public void setReadListener(final ReadListener listener) {
    throw new IllegalStateException("Not implemented");
  }
}
