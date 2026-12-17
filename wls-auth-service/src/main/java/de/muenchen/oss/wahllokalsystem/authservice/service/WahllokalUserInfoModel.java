package de.muenchen.oss.wahllokalsystem.authservice.service;

import java.time.LocalDate;
import java.util.List;

public record WahllokalUserInfoModel(
    String wahlbezirknummer,
    LocalDate wahltag,
    String wahlbezirkID,
    WahlbezirksartModel wahlbezirksart,
    List<WbidWahlnummerModel> wbid_wahlnummer) {}
