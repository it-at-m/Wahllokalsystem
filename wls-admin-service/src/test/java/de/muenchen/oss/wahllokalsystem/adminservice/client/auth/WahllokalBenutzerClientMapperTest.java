package de.muenchen.oss.wahllokalsystem.adminservice.client.auth;

import de.muenchen.oss.wahllokalsystem.adminservice.eai.auth.model.WahllokalUserInfoDTO;
import de.muenchen.oss.wahllokalsystem.adminservice.eai.auth.model.WahllokalUserInfoDTOWbidWahlnummerInner;
import de.muenchen.oss.wahllokalsystem.adminservice.eai.auth.model.WbidWahlnummerDTO;
import de.muenchen.oss.wahllokalsystem.adminservice.service.common.WahlbezirkArtModel;
import de.muenchen.oss.wahllokalsystem.adminservice.service.wahllokalbenutzer.TripleOfWahlbezirkIDWahlnummerWahlIDModel;
import de.muenchen.oss.wahllokalsystem.adminservice.service.wahllokalbenutzer.WahllokalBenutzerModel;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class WahllokalBenutzerClientMapperTest {

  private final WahllokalBenutzerClientMapper unitUnderTest =
      Mappers.getMapper(WahllokalBenutzerClientMapper.class);

  @Nested
  class ToDTO {

    @Nested
    class ToWahllokalUserInfoDTO {

      @Test
      void should_returnNull_when_nullIsGiven() {
        Assertions.assertThat(unitUnderTest.toDTO((WahllokalBenutzerModel) null)).isNull();
      }

      @Test
      void should_mapToWahllokalUserInfoDTO_when_givenModel() {
        val wahllokalBenutzerModel = getWahllokalBenutzerModelWithBWB();

        val result = unitUnderTest.toDTO(wahllokalBenutzerModel);

        val expectedWahllokalUserInfoDTO = getWahllokalUserInfoDTOWithBWB();

        Assertions.assertThat(result)
            .usingRecursiveComparison()
            .isEqualTo(expectedWahllokalUserInfoDTO);
      }

      @Test
      void should_mapEmptyAssignments_when_modelHasEmptyAssignments() {
        val model =
            new WahllokalBenutzerModel(
                "wahlbezirkID", "0001", LocalDate.now(), WahlbezirkArtModel.UWB, List.of());

        Assertions.assertThat(unitUnderTest.toDTO(model).getWbidWahlnummer()).isEmpty();
      }

      @Test
      void should_mapNullAssignments_when_modelHasNullAssignments() {
        val model =
            new WahllokalBenutzerModel(
                "wahlbezirkID", "0001", LocalDate.now(), WahlbezirkArtModel.UWB, null);

        Assertions.assertThat(unitUnderTest.toDTO(model).getWbidWahlnummer()).isNull();
      }
    }

    @Nested
    class ToListOfWahllokalUserInfoDTO {

      @Test
      void should_returnNull_when_nullIsGiven() {
        Assertions.assertThat(unitUnderTest.toDTO((List<WahllokalBenutzerModel>) null)).isNull();
      }

      @Test
      void should_mapToListOfWahllokalUserInfoDTO_when_givenListOfWahllokalBenutzerModel() {
        val wahllokalBenutzerModels = getListOfWahlLokalBenutzerModels();

        Assertions.assertThat(wahllokalBenutzerModels).isNotEmpty();

        val result = unitUnderTest.toDTO(wahllokalBenutzerModels);

        val expectedWahllokalUserInfoDTOs = getListOfWahlLokalUserInfoDTO();

        Assertions.assertThat(result).isEqualTo(expectedWahllokalUserInfoDTOs);
      }
    }

    @Nested
    class ToWbidWahlnummerDTO {

      @Test
      void should_returnNull_when_nullIsGiven() {
        Assertions.assertThat(unitUnderTest.toDTO((TripleOfWahlbezirkIDWahlnummerWahlIDModel) null))
            .isNull();
      }

      @Test
      void should_mapAllFields_when_givenTriple() {
        val model = new TripleOfWahlbezirkIDWahlnummerWahlIDModel("wahlbezirkID", "0", "wahlID");
        val expected =
            new WbidWahlnummerDTO().wahlbezirkID("wahlbezirkID").wahlnummer("0").wahlID("wahlID");
        Assertions.assertThat(unitUnderTest.toDTO(model)).isEqualTo(expected);
      }
    }
  }

  private List<WahllokalBenutzerModel> getListOfWahlLokalBenutzerModels() {
    val wahltag = LocalDate.now();
    List<WahllokalBenutzerModel> listOfWahlLokalBenutzerModel = new ArrayList<>();
    for (int i = 0; i < 3; i++) {
      WahlbezirkArtModel wahlbezirkModel =
          i % 2 == 0 ? WahlbezirkArtModel.UWB : WahlbezirkArtModel.BWB;
      val wahllokalBenutzerModel =
          new WahllokalBenutzerModel(
              String.format("wahlbezirkID%s_0", i),
              String.format("000%s", i),
              wahltag,
              wahlbezirkModel,
              List.of(
                  new TripleOfWahlbezirkIDWahlnummerWahlIDModel(
                      String.format("wahlbezirkID%s_0", i), "0", "wahlID0"),
                  new TripleOfWahlbezirkIDWahlnummerWahlIDModel(
                      String.format("wahlbezirkID%s_1", i), "1", "wahlID1"),
                  new TripleOfWahlbezirkIDWahlnummerWahlIDModel(
                      String.format("wahlbezirkID%s_2", i), "2", "wahlID2")));
      listOfWahlLokalBenutzerModel.add(wahllokalBenutzerModel);
    }
    return listOfWahlLokalBenutzerModel;
  }

  private List<WahllokalUserInfoDTO> getListOfWahlLokalUserInfoDTO() {
    val wahltag = LocalDate.now();
    List<WahllokalUserInfoDTO> listOfWahlLokalUserInfoDTO = new ArrayList<>();
    for (int i = 0; i < 3; i++) {
      WahllokalUserInfoDTO.WahlbezirksartEnum wahlbezirkModel =
          i % 2 == 0
              ? WahllokalUserInfoDTO.WahlbezirksartEnum.UWB
              : WahllokalUserInfoDTO.WahlbezirksartEnum.BWB;
      val wahllokalUserInfoDTO = new WahllokalUserInfoDTO();
      wahllokalUserInfoDTO.setWahlbezirkID(String.format("wahlbezirkID%s_0", i));
      wahllokalUserInfoDTO.setWahlbezirknummer(String.format("000%s", i));
      wahllokalUserInfoDTO.setWahltag(wahltag);
      wahllokalUserInfoDTO.setWahlbezirksart(wahlbezirkModel);
      wahllokalUserInfoDTO.setWbidWahlnummer(
          List.of(
              new WahllokalUserInfoDTOWbidWahlnummerInner()
                  .wahlbezirkID(String.format("wahlbezirkID%s_0", i))
                  .wahlnummer("0")
                  .wahlID("wahlID0"),
              new WahllokalUserInfoDTOWbidWahlnummerInner()
                  .wahlbezirkID(String.format("wahlbezirkID%s_1", i))
                  .wahlnummer("1")
                  .wahlID("wahlID1"),
              new WahllokalUserInfoDTOWbidWahlnummerInner()
                  .wahlbezirkID(String.format("wahlbezirkID%s_2", i))
                  .wahlnummer("2")
                  .wahlID("wahlID2")));
      listOfWahlLokalUserInfoDTO.add(wahllokalUserInfoDTO);
    }
    return listOfWahlLokalUserInfoDTO;
  }

  /** Data should match with getWahllokalUserInfoDTOWithBWB */
  private WahllokalBenutzerModel getWahllokalBenutzerModelWithBWB() {
    val wahltag = LocalDate.now();
    return new WahllokalBenutzerModel(
        "wahlbezirkID1_0",
        "0001",
        wahltag,
        WahlbezirkArtModel.BWB,
        List.of(
            new TripleOfWahlbezirkIDWahlnummerWahlIDModel("wahlbezirkID1_0", "0", "wahlID0"),
            new TripleOfWahlbezirkIDWahlnummerWahlIDModel("wahlbezirkID1_1", "1", "wahlID1"),
            new TripleOfWahlbezirkIDWahlnummerWahlIDModel("wahlbezirkID1_2", "2", "wahlID2")));
  }

  /** Data should match with getWahllokalBenutzerModelWithBWB */
  private WahllokalUserInfoDTO getWahllokalUserInfoDTOWithBWB() {
    val wahltag = LocalDate.now();
    val wahllokalUserInfoDTO = new WahllokalUserInfoDTO();
    wahllokalUserInfoDTO.setWahlbezirkID("wahlbezirkID1_0");
    wahllokalUserInfoDTO.setWahlbezirknummer("0001");
    wahllokalUserInfoDTO.setWahltag(wahltag);
    wahllokalUserInfoDTO.setWahlbezirksart(WahllokalUserInfoDTO.WahlbezirksartEnum.BWB);
    wahllokalUserInfoDTO.setWbidWahlnummer(
        List.of(
            new WahllokalUserInfoDTOWbidWahlnummerInner()
                .wahlbezirkID("wahlbezirkID1_0")
                .wahlnummer("0")
                .wahlID("wahlID0"),
            new WahllokalUserInfoDTOWbidWahlnummerInner()
                .wahlbezirkID("wahlbezirkID1_1")
                .wahlnummer("1")
                .wahlID("wahlID1"),
            new WahllokalUserInfoDTOWbidWahlnummerInner()
                .wahlbezirkID("wahlbezirkID1_2")
                .wahlnummer("2")
                .wahlID("wahlID2")));
    return wahllokalUserInfoDTO;
  }
}
