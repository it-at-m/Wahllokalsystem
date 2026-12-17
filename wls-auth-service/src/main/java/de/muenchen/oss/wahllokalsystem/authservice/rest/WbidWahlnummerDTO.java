package de.muenchen.oss.wahllokalsystem.authservice.rest;

import jakarta.validation.constraints.NotBlank;

public record WbidWahlnummerDTO(
    @NotBlank String wahlbezirkID, @NotBlank String wahlnummer, @NotBlank String wahlID) {}
