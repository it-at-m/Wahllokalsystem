package de.muenchen.oss.wahllokalsystem.adminservice.client.auth;

import de.muenchen.oss.wahllokalsystem.adminservice.eai.auth.model.WahllokalUserInfoDTO;
import de.muenchen.oss.wahllokalsystem.adminservice.eai.auth.model.WbidWahlnummerDTO;
import de.muenchen.oss.wahllokalsystem.adminservice.service.wahllokalbenutzer.TripleOfWahlbezirkIDWahlnummerWahlIDModel;
import de.muenchen.oss.wahllokalsystem.adminservice.service.wahllokalbenutzer.WahllokalBenutzerModel;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface WahllokalBenutzerClientMapper {
  @Mapping(target = "wbidWahlnummer", source = "wbid_wahlnummer")
  WahllokalUserInfoDTO toDTO(WahllokalBenutzerModel wahllokalBenutzerModel);

  WbidWahlnummerDTO toDTO(TripleOfWahlbezirkIDWahlnummerWahlIDModel model);

  List<WahllokalUserInfoDTO> toDTO(List<WahllokalBenutzerModel> wahllokalBenutzerModelList);
}
