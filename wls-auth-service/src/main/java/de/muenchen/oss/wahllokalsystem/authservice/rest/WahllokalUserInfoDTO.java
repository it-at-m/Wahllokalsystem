package de.muenchen.oss.wahllokalsystem.authservice.rest;

import java.time.LocalDate;
import java.util.List;

public record WahllokalUserInfoDTO(
    String wahlbezirknummer,
    LocalDate wahltag,
    String wahlbezirkID,
    WahlbezirksartDTO wahlbezirksart,
    List<WbidWahlnummerDTO> wbid_wahlnummer) {}
