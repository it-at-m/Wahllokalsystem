/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2026
 */
package de.muenchen.oss.wahllokalsystem.wls.common.web.nfcconverter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.web.servlet.FilterRegistration;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Spring-Filter, der eine NFC-Normalisierung aller <em>sicher textuellen</em> Inhalte durchführt.
 * <strong>Achtung:</strong>
 *
 * <ul>
 *   <li>Alle Datenströme die in Zusammenhang mit Multipart-Requests stehen werden nicht nach NFC
 *       normalisiert. Grund ist, dass hier binäre Datenströme übergeben werden und diese i.d.R.
 *       nicht einfacher Text sind. Falls notwendig bzw. sinnvoll kann bzw. muss die Anwendungslogik
 *       oder eine geeignete Bibliothek ggf. eine NFC-Normalisierung durchgeführt werden.
 *   <li>NFC-Normalisierung kann nur auf der Zeichenebene durchgeführt werden und für die
 *       Konvertierung von binären Datenströmen ist die Kenntnis des Datenformats notwendig, was die
 *       Kenntnis des verwendeten Charsets impliziert. Dies lässt die NFC-Normalisierung in einem
 *       generischen Filter sinnvoll erscheinen.
 * </ul>
 *
 * @see java.text.Normalizer
 * @see HttpServletRequest#getPart(String)
 * @see HttpServletRequest#getParts()
 */
@Component
@FilterRegistration(urlPatterns = "/*")
@Slf4j
public class NfcRequestFilter extends OncePerRequestFilter {

  private static final Set<String> CONTENT_TYPES =
      new HashSet<>(Arrays.asList("text/plain", "application/json", "text/html"));

  @Override
  protected void doFilterInternal(
      final HttpServletRequest request,
      @NonNull final HttpServletResponse response,
      @NonNull final FilterChain filterChain)
      throws ServletException, IOException {

    log.debug("Request-Type={}", request.getClass().getName());
    log.debug("Intercepting request for URI {}", request.getRequestURI());

    final String contentType = request.getContentType();
    log.debug("ContentType for request with URI: \"{}\"", contentType);

    if (contentType != null && CONTENT_TYPES.stream().anyMatch(contentType::startsWith)) {

      log.debug("Processing request {}.", request.getRequestURI());

      filterChain.doFilter(new NfcRequest(request), response);
    } else {
      log.debug(
          "Skip processing of HTTP request since it's content type \"{}\" is not in whitelist.",
          contentType);
      filterChain.doFilter(request, response);
    }
  }
}
