import type { Ergebnisse } from "@/types/ergebnismeldung/common/Ergebnisse.ts";
import type { MbwErgebnisseAndWahlvorschlag } from "@/types/ergebnismeldung/MBW/MbwErgebnisseAndWahlvorschlag.ts";

import { createTestingPinia } from "@pinia/testing";
import { useCommonTestDataFactory } from "@tests/utils/common/CommonTestDataFactory.ts";
import { useErgebnisseTestDataFactory } from "@tests/utils/ergebnismeldung/common/ergebnisseTestDataFactory.ts";
import { useUserTestDataFactory } from "@tests/utils/user/UserTestDataFactory.ts";
import { useWahlTestDataFactory } from "@tests/utils/wahl/WahlTestDataFactory.ts";
import { useWahlvorschlaegeTestDataFactory } from "@tests/utils/wahlvorschlaege/WahlvorschlaegeTestDataFactory.ts";
import { spyOn } from "storybook/test";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { useDateTimeFormatter } from "@/composables/common/dateTimeFormatter.ts";
import { useMbwUtils } from "@/composables/ergebnismeldung/MBW/mbwUtils.ts";
import { useUserStore } from "@/stores/userStore.ts";
import { MeldungsArtEnum } from "@/types/ergebnismeldung/common/MeldungsartEnum.ts";
import { StapelArtEnum } from "@/types/ergebnismeldung/common/StapelArtEnum.ts";

const mockDefinitions = vi.hoisted(() => ({
  postErgebnisse: vi.fn(),
  getErgebnisse: vi.fn(),
  postSchnellmeldung: vi.fn(),
  postNiederschrift: vi.fn(),
  getWahlOrUndefinedById: vi.fn(),
  getWahlvorschlaege: vi.fn(),
  mapErgebnisseFromErgebnisseAndWahlvorschlagListToErgebnisse: vi.fn(),
  getStatus: vi.fn(),
  getAusdruck: vi.fn(),
  postStatus: vi.fn(),
  postAusdruck: vi.fn(),
}));

vi.mock(
  import("@/composables/ergebnismeldung/common/ergebnisService.ts"),
  async (importOriginal) => {
    const mod = await importOriginal();
    return {
      useErgebnisService: () => ({
        ...mod.useErgebnisService(),
        postErgebnisse: mockDefinitions.postErgebnisse,
        getErgebnisse: mockDefinitions.getErgebnisse,
        postSchnellmeldung: mockDefinitions.postSchnellmeldung,
        postNiederschrift: mockDefinitions.postNiederschrift,
      }),
    };
  }
);
vi.mock(
  "@/composables/ergebnismeldung/MBW/mbwErgebnisAndWahlvorschlagMapper.ts",
  () => ({
    useMbwErgebnisAndWahlvorschlagMapper: () => ({
      mapErgebnisseFromErgebnisseAndWahlvorschlagListToErgebnisse:
        mockDefinitions.mapErgebnisseFromErgebnisseAndWahlvorschlagListToErgebnisse,
    }),
  })
);
vi.mock(
  import("@/composables/wahlvorschlaege/wahlvorschlaegeService.ts"),
  () => ({
    useWahlvorschlaegeService: () => ({
      getWahlvorschlaege: mockDefinitions.getWahlvorschlaege,
    }),
  })
);
vi.mock(
  import("@/composables/ergebnismeldung/common/statusService.ts"),
  () => ({
    useStatusService: () => ({
      getStatus: mockDefinitions.getStatus,
      postStatus: mockDefinitions.postStatus,
    }),
  })
);
vi.mock(
  import("@/composables/ergebnismeldung/common/ausdruckService.ts"),
  () => ({
    useAusdruckService: () => ({
      getAusdruck: mockDefinitions.getAusdruck,
      postAusdruck: mockDefinitions.postAusdruck,
    }),
  })
);
vi.mock("@/stores/wahlenStore.ts", () => ({
  useWahlenStore: () => ({
    wahlenActions: {
      getWahlOrUndefinedById: mockDefinitions.getWahlOrUndefinedById,
    },
  }),
}));

const { generateRandomString } = useCommonTestDataFactory();
const { createErgebnis, prepareErgebnisse, prepareErgebnis } =
  useErgebnisseTestDataFactory();
const { createWahlvorschlag, prepareWahlvorschlag, prepareWahlvorschlaege } =
  useWahlvorschlaegeTestDataFactory();
const { createWahl } = useWahlTestDataFactory();
const { prepareUser } = useUserTestDataFactory();
const { toYyyyMmDdWithTimeWithoutTimezoneOffset } = useDateTimeFormatter();

const mockedNow = new Date();

describe("mbwUtils", () => {
  const wahlID = generateRandomString(10);
  const wahlbezirkID = generateRandomString(10);

  let unitUnderTest: ReturnType<typeof useMbwUtils>;

  beforeEach(() => {
    createTestingPinia({ createSpy: vi.fn, stubActions: false });
    unitUnderTest = useMbwUtils(wahlID, wahlbezirkID);

    vi.useFakeTimers({
      now: mockedNow,
    });
    vi.setSystemTime(mockedNow);
  });

  afterEach(() => {
    vi.clearAllMocks();
    vi.useRealTimers();
  });

  describe("saveGueltigeErgebnisse", () => {
    const ergebnisA1 = createErgebnis();
    const ergebnisA2 = createErgebnis();
    const ergebnisB1 = createErgebnis();
    const ergebnisB2 = createErgebnis();
    const wahlvorschlag1 = createWahlvorschlag();
    const wahlvorschlag2 = createWahlvorschlag();

    const mockedErgebnisseWithWahlvorschlag: MbwErgebnisseAndWahlvorschlag[] = [
      {
        ergebnisStapelA: ergebnisA1,
        ergebnisStapelB: ergebnisB1,
        wahlvorschlag: wahlvorschlag1,
      },
      {
        ergebnisStapelA: ergebnisA2,
        ergebnisStapelB: ergebnisB2,
        wahlvorschlag: wahlvorschlag2,
      },
    ];

    const ergebnisseStaplA: Ergebnisse = prepareErgebnisse()
      .bezirkUndWahlIDStapelart({
        wahlID: wahlID,
        wahlbezirkID: wahlbezirkID,
        stapelArt: StapelArtEnum.MbwA,
      })
      .ergebnisse([
        {
          wahlvorschlagID: wahlvorschlag1.identifikator,
          kandidatID: null,
          wahlvorschlagsOrdnungszahl: wahlvorschlag1.ordnungszahl,
          ergebnis: ergebnisA1.ergebnis,
          numIndex: null,
        },
        {
          wahlvorschlagID: wahlvorschlag2.identifikator,
          kandidatID: null,
          wahlvorschlagsOrdnungszahl: wahlvorschlag2.ordnungszahl,
          ergebnis: ergebnisA2.ergebnis,
          numIndex: null,
        },
      ])
      .build();

    const ergebnisseStaplB = prepareErgebnisse()
      .bezirkUndWahlIDStapelart({
        wahlID: wahlID,
        wahlbezirkID: wahlbezirkID,
        stapelArt: StapelArtEnum.MbwB,
      })
      .ergebnisse([
        {
          wahlvorschlagID: wahlvorschlag1.identifikator,
          kandidatID: null,
          wahlvorschlagsOrdnungszahl: wahlvorschlag1.ordnungszahl,
          ergebnis: ergebnisB1.ergebnis,
          numIndex: null,
        },
        {
          wahlvorschlagID: wahlvorschlag2.identifikator,
          kandidatID: null,
          wahlvorschlagsOrdnungszahl: wahlvorschlag2.ordnungszahl,
          ergebnis: ergebnisB2.ergebnis,
          numIndex: null,
        },
      ])
      .build();

    it("should_saveErgebnisseForStapelA_when_givenValidErgebnisse", async () => {
      mockDefinitions.mapErgebnisseFromErgebnisseAndWahlvorschlagListToErgebnisse.mockReturnValueOnce(
        ergebnisseStaplA
      );
      mockDefinitions.mapErgebnisseFromErgebnisseAndWahlvorschlagListToErgebnisse.mockReturnValueOnce(
        ergebnisseStaplB
      );

      expect(unitUnderTest.isErgebnisseSaving.value).toStrictEqual(false);
      const saveErgebnissePromise = unitUnderTest.saveGueltigeErgebnisse(
        mockedErgebnisseWithWahlvorschlag
      );
      expect(unitUnderTest.isErgebnisseSaving.value).toStrictEqual(true);

      await saveErgebnissePromise;

      expect(unitUnderTest.isErgebnisseSaving.value).toStrictEqual(false);
      expect(
        mockDefinitions.mapErgebnisseFromErgebnisseAndWahlvorschlagListToErgebnisse
      ).toHaveBeenCalledTimes(2);
      expect(
        mockDefinitions
          .mapErgebnisseFromErgebnisseAndWahlvorschlagListToErgebnisse.mock
          .calls
      ).toStrictEqual([
        [StapelArtEnum.MbwA, mockedErgebnisseWithWahlvorschlag],
        [StapelArtEnum.MbwB, mockedErgebnisseWithWahlvorschlag],
      ]);
      expect(mockDefinitions.postErgebnisse).toHaveBeenCalledTimes(2);
      expect(mockDefinitions.postErgebnisse.mock.calls).toStrictEqual([
        [wahlbezirkID, wahlID, StapelArtEnum.MbwA, ergebnisseStaplA, true],
        [wahlbezirkID, wahlID, StapelArtEnum.MbwB, ergebnisseStaplB, true],
      ]);
    });

    it("should_sendEmptyErgebnisse_when_noErgebnisseAreGiven", async () => {
      const ergebnisseAndWahlvorschlag: MbwErgebnisseAndWahlvorschlag[] = [];

      ergebnisseStaplA.ergebnisse = [];
      ergebnisseStaplB.ergebnisse = [];

      mockDefinitions.mapErgebnisseFromErgebnisseAndWahlvorschlagListToErgebnisse.mockReturnValueOnce(
        ergebnisseStaplA
      );
      mockDefinitions.mapErgebnisseFromErgebnisseAndWahlvorschlagListToErgebnisse.mockReturnValueOnce(
        ergebnisseStaplB
      );

      expect(unitUnderTest.isErgebnisseSaving.value).toStrictEqual(false);
      const saveErgebnissePromise = unitUnderTest.saveGueltigeErgebnisse(
        ergebnisseAndWahlvorschlag
      );
      expect(unitUnderTest.isErgebnisseSaving.value).toStrictEqual(true);

      await saveErgebnissePromise;

      expect(unitUnderTest.isErgebnisseSaving.value).toStrictEqual(false);
      expect(
        mockDefinitions.mapErgebnisseFromErgebnisseAndWahlvorschlagListToErgebnisse
      ).toHaveBeenCalledTimes(2);
      expect(
        mockDefinitions
          .mapErgebnisseFromErgebnisseAndWahlvorschlagListToErgebnisse.mock
          .calls
      ).toStrictEqual([
        [StapelArtEnum.MbwA, ergebnisseAndWahlvorschlag],
        [StapelArtEnum.MbwB, ergebnisseAndWahlvorschlag],
      ]);
      expect(mockDefinitions.postErgebnisse).toHaveBeenCalledTimes(2);
      expect(mockDefinitions.postErgebnisse.mock.calls).toStrictEqual([
        [wahlbezirkID, wahlID, StapelArtEnum.MbwA, ergebnisseStaplA, true],
        [wahlbezirkID, wahlID, StapelArtEnum.MbwB, ergebnisseStaplB, true],
      ]);
    });

    it("should_throwError_when_calledServiceThrowsError", async () => {
      mockDefinitions.postErgebnisse.mockRejectedValue(
        new Error("service call failed")
      );

      await expect(
        unitUnderTest.saveGueltigeErgebnisse(mockedErgebnisseWithWahlvorschlag)
      ).rejects.toThrow();
    });
  });

  describe("loadAndCombineErgebnisseAndWahlvorschlaege", () => {
    it("should_loadErgebnisseAndWahlvorschlaegeAndSortAndReturnMbwErgebnisseAndWahlvorschlaegeList_when_called", async () => {
      const wahlvorschlag1 = prepareWahlvorschlag().ordnungszahl(1).build();
      const wahlvorschlag2 = prepareWahlvorschlag().ordnungszahl(2).build();

      const ergebnisA1 = createErgebnis();
      const ergebnisA2 = createErgebnis();
      const ergebnisB1 = createErgebnis();
      const ergebnisB2 = createErgebnis();

      const mockedErgebnisseStaplA: Ergebnisse = prepareErgebnisse()
        .bezirkUndWahlIDStapelart({
          wahlID: wahlID,
          wahlbezirkID: wahlbezirkID,
          stapelArt: StapelArtEnum.MbwA,
        })
        .ergebnisse([
          {
            wahlvorschlagID: wahlvorschlag1.identifikator,
            kandidatID: null,
            wahlvorschlagsOrdnungszahl: wahlvorschlag1.ordnungszahl,
            ergebnis: ergebnisA1.ergebnis,
            numIndex: null,
          },
          {
            wahlvorschlagID: wahlvorschlag2.identifikator,
            kandidatID: null,
            wahlvorschlagsOrdnungszahl: wahlvorschlag2.ordnungszahl,
            ergebnis: ergebnisA2.ergebnis,
            numIndex: null,
          },
        ])
        .build();

      const mockedErgebnisseStaplB = prepareErgebnisse()
        .bezirkUndWahlIDStapelart({
          wahlID: wahlID,
          wahlbezirkID: wahlbezirkID,
          stapelArt: StapelArtEnum.MbwB,
        })
        .ergebnisse([
          {
            wahlvorschlagID: wahlvorschlag1.identifikator,
            kandidatID: null,
            wahlvorschlagsOrdnungszahl: wahlvorschlag1.ordnungszahl,
            ergebnis: ergebnisB1.ergebnis,
            numIndex: null,
          },
          {
            wahlvorschlagID: wahlvorschlag2.identifikator,
            kandidatID: null,
            wahlvorschlagsOrdnungszahl: wahlvorschlag2.ordnungszahl,
            ergebnis: ergebnisB2.ergebnis,
            numIndex: null,
          },
        ])
        .build();

      const sortedWahlvorschlaege = prepareWahlvorschlaege()
        .wahlID(wahlID)
        .wahlbezirkID(wahlbezirkID)
        .wahlvorschlaege([wahlvorschlag1, wahlvorschlag2])
        .build();

      mockDefinitions.getWahlvorschlaege.mockResolvedValue(
        sortedWahlvorschlaege
      );
      mockDefinitions.getErgebnisse.mockResolvedValueOnce(
        mockedErgebnisseStaplA
      );
      mockDefinitions.getErgebnisse.mockResolvedValueOnce(
        mockedErgebnisseStaplB
      );

      const expectedResult: MbwErgebnisseAndWahlvorschlag[] = [
        {
          ergebnisStapelA: prepareErgebnis()
            .wahlvorschlagID(wahlvorschlag1.identifikator)
            .wahlvorschlagsOrdnungszahl(wahlvorschlag1.ordnungszahl)
            .ergebnis(ergebnisA1.ergebnis)
            .build(),
          ergebnisStapelB: prepareErgebnis()
            .wahlvorschlagID(wahlvorschlag1.identifikator)
            .wahlvorschlagsOrdnungszahl(wahlvorschlag1.ordnungszahl)
            .ergebnis(ergebnisB1.ergebnis)
            .build(),
          wahlvorschlag: wahlvorschlag1,
        },
        {
          ergebnisStapelA: prepareErgebnis()
            .wahlvorschlagID(wahlvorschlag2.identifikator)
            .wahlvorschlagsOrdnungszahl(wahlvorschlag2.ordnungszahl)
            .ergebnis(ergebnisA2.ergebnis)
            .build(),
          ergebnisStapelB: prepareErgebnis()
            .wahlvorschlagID(wahlvorschlag2.identifikator)
            .wahlvorschlagsOrdnungszahl(wahlvorschlag2.ordnungszahl)
            .ergebnis(ergebnisB2.ergebnis)
            .build(),
          wahlvorschlag: wahlvorschlag2,
        },
      ];

      const result =
        await unitUnderTest.loadAndCombineErgebnisseAndWahlvorschlaege();

      let expectedOrdnungszahl = 1;

      result.forEach((ergebnisseAndwWahlvorschlag) => {
        expect(ergebnisseAndwWahlvorschlag.wahlvorschlag.ordnungszahl).toBe(
          expectedOrdnungszahl
        );
        expectedOrdnungszahl++;
      });
      expect(mockDefinitions.getWahlvorschlaege.mock.calls).toStrictEqual([
        [wahlID, wahlbezirkID],
      ]);
      expect(result).toStrictEqual(expectedResult);
    });

    it("should_throwError_when_calledServiceThrowsError", async () => {
      mockDefinitions.getWahlvorschlaege.mockRejectedValue(
        new Error("service call failed")
      );

      await expect(
        unitUnderTest.loadAndCombineErgebnisseAndWahlvorschlaege()
      ).rejects.toThrow();
    });

    it("should_returnErgebnisseWithEmptyErgebnisse_when_noDataFromApiCallGiven", async () => {
      const wahlvorschlag1 = prepareWahlvorschlag().ordnungszahl(1).build();
      const wahlvorschlag2 = prepareWahlvorschlag().ordnungszahl(2).build();

      const sortedWahlvorschlaege = prepareWahlvorschlaege()
        .wahlID(wahlID)
        .wahlbezirkID(wahlbezirkID)
        .wahlvorschlaege([wahlvorschlag1, wahlvorschlag2])
        .build();

      mockDefinitions.getWahlvorschlaege.mockResolvedValue(
        sortedWahlvorschlaege
      );
      mockDefinitions.getErgebnisse.mockResolvedValueOnce(null);
      mockDefinitions.getErgebnisse.mockResolvedValueOnce(null);

      const expectedResult: MbwErgebnisseAndWahlvorschlag[] = [
        {
          ergebnisStapelA: prepareErgebnis()
            .wahlvorschlagID(wahlvorschlag1.identifikator)
            .wahlvorschlagsOrdnungszahl(wahlvorschlag1.ordnungszahl)
            .ergebnis(null)
            .build(),
          ergebnisStapelB: prepareErgebnis()
            .wahlvorschlagID(wahlvorschlag1.identifikator)
            .wahlvorschlagsOrdnungszahl(wahlvorschlag1.ordnungszahl)
            .ergebnis(null)
            .build(),
          wahlvorschlag: wahlvorschlag1,
        },
        {
          ergebnisStapelA: prepareErgebnis()
            .wahlvorschlagID(wahlvorschlag2.identifikator)
            .wahlvorschlagsOrdnungszahl(wahlvorschlag2.ordnungszahl)
            .ergebnis(null)
            .build(),
          ergebnisStapelB: prepareErgebnis()
            .wahlvorschlagID(wahlvorschlag2.identifikator)
            .wahlvorschlagsOrdnungszahl(wahlvorschlag2.ordnungszahl)
            .ergebnis(null)
            .build(),
          wahlvorschlag: wahlvorschlag2,
        },
      ];

      const result =
        await unitUnderTest.loadAndCombineErgebnisseAndWahlvorschlaege();

      expect(result).toStrictEqual(expectedResult);
    });
  });

  describe("sendSchnellmeldung", () => {
    it("should_callPostSchnellmeldung_when_wahlForWahlIdIsGiven", async () => {
      mockDefinitions.postSchnellmeldung.mockResolvedValueOnce(null);

      const mockedWahl = createWahl();
      mockDefinitions.getWahlOrUndefinedById.mockReturnValue(mockedWahl);

      const userWahlbezirkID = generateRandomString(10);
      useUserStore().setUser(
        prepareUser().wahlbezirkID(userWahlbezirkID).build()
      );

      const spyOnValueSetterOfIsSendingSchnellmeldung = spyOn(
        unitUnderTest.isSendingSchnellmeldung,
        "value",
        "set"
      );

      expect(unitUnderTest.isSendingSchnellmeldung.value).toStrictEqual(false);

      await unitUnderTest.sendSchnellmeldung();

      expect(mockDefinitions.postStatus).toHaveBeenCalledWith(
        wahlID,
        wahlbezirkID,
        {
          bezirkUndWahlID: {
            wahlID: wahlID,
            wahlbezirkID: wahlbezirkID,
          },
          niederschrift: {
            gedruckt: false,
            sendeuhrzeit: undefined,
            uebermittelt: undefined,
            validierungsstatus: "NICHT_VALIDIERT",
          },
          schnellmeldung: {
            gedruckt: false,
            sendeuhrzeit: toYyyyMmDdWithTimeWithoutTimezoneOffset(mockedNow),
            uebermittelt: true,
            validierungsstatus: "VALIDE",
          },
        },
        false
      );

      expect(
        spyOnValueSetterOfIsSendingSchnellmeldung.mock.calls
      ).toStrictEqual([[true], [false]]);
      expect(mockDefinitions.postSchnellmeldung.mock.calls).toStrictEqual([
        [
          wahlID,
          wahlbezirkID,
          userWahlbezirkID,
          mockedWahl.waehlerverzeichnisNummer,
        ],
      ]);

      spyOnValueSetterOfIsSendingSchnellmeldung.mockRestore();
    });

    it("should_notCallPostSchnellmeldung_when_wahlForWahlIdIsNotGiven", async () => {
      mockDefinitions.getWahlOrUndefinedById.mockReturnValue(undefined);

      const userWahlbezirkID = generateRandomString(10);
      useUserStore().setUser(
        prepareUser().wahlbezirkID(userWahlbezirkID).build()
      );

      const spyOnValueSetterOfIsSendingSchnellmeldung = spyOn(
        unitUnderTest.isSendingSchnellmeldung,
        "value",
        "set"
      );

      expect(unitUnderTest.isSendingSchnellmeldung.value).toStrictEqual(false);

      await unitUnderTest.sendSchnellmeldung();

      expect(
        spyOnValueSetterOfIsSendingSchnellmeldung.mock.calls
      ).toStrictEqual([[true], [false]]);
      expect(
        mockDefinitions.postSchnellmeldung.mock.calls.length
      ).toStrictEqual(0);

      spyOnValueSetterOfIsSendingSchnellmeldung.mockRestore();
    });

    it("should_updateIsSendingSchnellmeldung_when_apiCallFailed", async () => {
      const mockedServiceError = new Error("mocked service call failed");
      mockDefinitions.postSchnellmeldung.mockRejectedValue(mockedServiceError);

      const mockedWahl = createWahl();
      mockDefinitions.getWahlOrUndefinedById.mockReturnValue(mockedWahl);

      const userWahlbezirkID = generateRandomString(10);
      useUserStore().setUser(
        prepareUser().wahlbezirkID(userWahlbezirkID).build()
      );

      const spyOnValueSetterOfIsSendingSchnellmeldung = spyOn(
        unitUnderTest.isSendingSchnellmeldung,
        "value",
        "set"
      );

      await unitUnderTest.sendSchnellmeldung();

      expect(mockDefinitions.postStatus).toHaveBeenCalledWith(
        wahlID,
        wahlbezirkID,
        {
          bezirkUndWahlID: {
            wahlID: wahlID,
            wahlbezirkID: wahlbezirkID,
          },
          niederschrift: {
            gedruckt: false,
            sendeuhrzeit: undefined,
            uebermittelt: undefined,
            validierungsstatus: "NICHT_VALIDIERT",
          },
          schnellmeldung: {
            gedruckt: false,
            sendeuhrzeit: toYyyyMmDdWithTimeWithoutTimezoneOffset(mockedNow),
            uebermittelt: false,
            validierungsstatus: "VALIDE",
          },
        },
        false
      );

      expect(unitUnderTest.isSendingSchnellmeldung.value).toStrictEqual(false);

      expect(
        spyOnValueSetterOfIsSendingSchnellmeldung.mock.calls
      ).toStrictEqual([[true], [false]]);
      expect(mockDefinitions.postSchnellmeldung.mock.calls).toStrictEqual([
        [
          wahlID,
          wahlbezirkID,
          userWahlbezirkID,
          mockedWahl.waehlerverzeichnisNummer,
        ],
      ]);

      spyOnValueSetterOfIsSendingSchnellmeldung.mockRestore();
    });
  });

  describe("sendNiederschrift", () => {
    it("should_callPostNiederschrift_when_wahlForWahlIdIsGiven", async () => {
      mockDefinitions.postNiederschrift.mockResolvedValueOnce(null);
      mockDefinitions.getStatus.mockResolvedValue(null);

      const mockedWahl = createWahl();
      mockDefinitions.getWahlOrUndefinedById.mockReturnValue(mockedWahl);

      const userWahlbezirkID = generateRandomString(10);
      useUserStore().setUser(
        prepareUser().wahlbezirkID(userWahlbezirkID).build()
      );

      const spyOnValueSetterOfIsSendingNiederschrift = spyOn(
        unitUnderTest.isSendingNiederschrift,
        "value",
        "set"
      );

      expect(unitUnderTest.isSendingNiederschrift.value).toStrictEqual(false);

      await unitUnderTest.sendNiederschrift();

      expect(mockDefinitions.postStatus).toHaveBeenCalledWith(
        wahlID,
        wahlbezirkID,
        {
          bezirkUndWahlID: {
            wahlID: wahlID,
            wahlbezirkID: wahlbezirkID,
          },
          niederschrift: {
            gedruckt: false,
            sendeuhrzeit: toYyyyMmDdWithTimeWithoutTimezoneOffset(mockedNow),
            uebermittelt: true,
            validierungsstatus: "VALIDE",
          },
          schnellmeldung: {
            gedruckt: false,
            sendeuhrzeit: undefined,
            uebermittelt: undefined,
            validierungsstatus: "NICHT_VALIDIERT",
          },
        },
        false
      );

      expect(spyOnValueSetterOfIsSendingNiederschrift.mock.calls).toStrictEqual(
        [[true], [false]]
      );
      expect(mockDefinitions.postNiederschrift.mock.calls).toStrictEqual([
        [
          wahlID,
          wahlbezirkID,
          mockedWahl.waehlerverzeichnisNummer,
          userWahlbezirkID,
        ],
      ]);

      spyOnValueSetterOfIsSendingNiederschrift.mockRestore();
    });

    it("should_notCallPostNiederschrift_when_wahlForWahlIdIsNotGiven", async () => {
      mockDefinitions.getWahlOrUndefinedById.mockReturnValue(undefined);

      const userWahlbezirkID = generateRandomString(10);
      useUserStore().setUser(
        prepareUser().wahlbezirkID(userWahlbezirkID).build()
      );

      const spyOnValueSetterOfIsSendingNiederschrift = spyOn(
        unitUnderTest.isSendingNiederschrift,
        "value",
        "set"
      );

      expect(unitUnderTest.isSendingNiederschrift.value).toStrictEqual(false);

      await unitUnderTest.sendNiederschrift();

      expect(spyOnValueSetterOfIsSendingNiederschrift.mock.calls).toStrictEqual(
        [[true], [false]]
      );
      expect(mockDefinitions.postNiederschrift.mock.calls.length).toStrictEqual(
        0
      );

      spyOnValueSetterOfIsSendingNiederschrift.mockRestore();
    });

    it("should_updateIsSendingNiederschrift_when_apiCallFailed", async () => {
      const mockedServiceError = new Error("mocked service call failed");
      mockDefinitions.postNiederschrift.mockRejectedValue(mockedServiceError);

      const mockedWahl = createWahl();
      mockDefinitions.getWahlOrUndefinedById.mockReturnValue(mockedWahl);

      const userWahlbezirkID = generateRandomString(10);
      useUserStore().setUser(
        prepareUser().wahlbezirkID(userWahlbezirkID).build()
      );

      const spyOnValueSetterOfIsSendingNiederschrift = spyOn(
        unitUnderTest.isSendingNiederschrift,
        "value",
        "set"
      );

      await unitUnderTest.sendNiederschrift();

      expect(mockDefinitions.postStatus).toHaveBeenCalledWith(
        wahlID,
        wahlbezirkID,
        {
          bezirkUndWahlID: {
            wahlID: wahlID,
            wahlbezirkID: wahlbezirkID,
          },
          niederschrift: {
            gedruckt: false,
            sendeuhrzeit: toYyyyMmDdWithTimeWithoutTimezoneOffset(mockedNow),
            uebermittelt: false,
            validierungsstatus: "VALIDE",
          },
          schnellmeldung: {
            gedruckt: false,
            sendeuhrzeit: undefined,
            uebermittelt: undefined,
            validierungsstatus: "NICHT_VALIDIERT",
          },
        },
        false
      );

      expect(unitUnderTest.isSendingNiederschrift.value).toStrictEqual(false);

      expect(spyOnValueSetterOfIsSendingNiederschrift.mock.calls).toStrictEqual(
        [[true], [false]]
      );
      expect(mockDefinitions.postNiederschrift.mock.calls).toStrictEqual([
        [
          wahlID,
          wahlbezirkID,
          mockedWahl.waehlerverzeichnisNummer,
          userWahlbezirkID,
        ],
      ]);

      spyOnValueSetterOfIsSendingNiederschrift.mockRestore();
    });
  });

  describe("sendAusdruckSchnellmeldung", () => {
    it("should_saveAusdruckAndUpdateStatus_when_schnellmeldungDruckenIsCalled", async () => {
      const ausdruck = "<html>Schnellmeldung</html>";
      mockDefinitions.postAusdruck.mockResolvedValueOnce(undefined);

      await unitUnderTest.sendAusdruckSchnellmeldung(ausdruck);

      expect(mockDefinitions.postAusdruck).toHaveBeenCalledWith(
        wahlbezirkID,
        wahlID,
        MeldungsArtEnum.Schnellmeldung,
        ausdruck
      );
      expect(
        mockDefinitions.postAusdruck.mock.invocationCallOrder[0]
      ).toBeLessThan(mockDefinitions.postStatus.mock.invocationCallOrder[0]);

      expect(mockDefinitions.postStatus).toHaveBeenCalledWith(
        wahlID,
        wahlbezirkID,
        {
          bezirkUndWahlID: {
            wahlID: wahlID,
            wahlbezirkID: wahlbezirkID,
          },
          niederschrift: {
            gedruckt: false,
            sendeuhrzeit: undefined,
            uebermittelt: undefined,
            validierungsstatus: "NICHT_VALIDIERT",
          },
          schnellmeldung: {
            gedruckt: true,
            sendeuhrzeit: undefined,
            uebermittelt: undefined,
            validierungsstatus: "NICHT_VALIDIERT",
          },
        },
        false
      );
    });

    it("should_notUpdateStatus_when_savingAusdruckFails", async () => {
      const error = new Error("saving failed");
      mockDefinitions.postAusdruck.mockRejectedValueOnce(error);

      await expect(
        unitUnderTest.sendAusdruckSchnellmeldung("<html>Schnellmeldung</html>")
      ).rejects.toThrow(error);

      expect(mockDefinitions.postStatus).not.toHaveBeenCalled();
    });
  });

  describe("sendAusdruckNiederschrift", () => {
    it("should_updateStatusWithGedrucktTrue_when_postAusdruckSucceed", async () => {
      mockDefinitions.postAusdruck.mockResolvedValue(null);

      await unitUnderTest.sendAusdruckNiederschrift(
        MeldungsArtEnum.Niederschrift,
        "ausdruck"
      );

      expect(mockDefinitions.postStatus).toHaveBeenCalledWith(
        wahlID,
        wahlbezirkID,
        {
          bezirkUndWahlID: {
            wahlID: wahlID,
            wahlbezirkID: wahlbezirkID,
          },
          niederschrift: {
            gedruckt: true,
            sendeuhrzeit: undefined,
            uebermittelt: undefined,
            validierungsstatus: "NICHT_VALIDIERT",
          },
          schnellmeldung: {
            gedruckt: false,
            sendeuhrzeit: undefined,
            uebermittelt: undefined,
            validierungsstatus: "NICHT_VALIDIERT",
          },
        },
        false
      );
    });

    it("should_propagateErrorAndNotUpdateStatus_when_postAusdruckFails", async () => {
      const mockedServiceError = new Error("mocked service call failed");
      mockDefinitions.postAusdruck.mockRejectedValueOnce(mockedServiceError);

      await expect(
        unitUnderTest.sendAusdruckNiederschrift(
          MeldungsArtEnum.Niederschrift,
          "ausdruck"
        )
      ).rejects.toBe(mockedServiceError);

      expect(mockDefinitions.postStatus).not.toHaveBeenCalled();
    });

    it("should_propagateError_when_postStatusFails", async () => {
      const mockedServiceError = new Error("status save failed");
      mockDefinitions.postAusdruck.mockResolvedValueOnce(null);
      mockDefinitions.postStatus.mockRejectedValueOnce(mockedServiceError);

      await expect(
        unitUnderTest.sendAusdruckNiederschrift(
          MeldungsArtEnum.Niederschrift,
          "ausdruck"
        )
      ).rejects.toBe(mockedServiceError);

      expect(mockDefinitions.postAusdruck).toHaveBeenCalledOnce();
      expect(mockDefinitions.postStatus).toHaveBeenCalledOnce();
    });
  });

  describe("getAusdruckNiederschrift", () => {
    it("should_returnAusdruck_when_ausdruckServiceReturnsAusdruck", async () => {
      const ausdruck = '<html lang="en">niederschrift</html>';
      mockDefinitions.getAusdruck.mockResolvedValue(ausdruck);

      const result = await unitUnderTest.getAusdruckNiederschrift();

      expect(result).toStrictEqual(ausdruck);
      expect(mockDefinitions.getAusdruck).toHaveBeenCalledWith(
        wahlbezirkID,
        wahlID,
        MeldungsArtEnum.Niederschrift
      );
    });

    it("should_throwError_when_ausdruckServiceThrowsError", async () => {
      mockDefinitions.getAusdruck.mockRejectedValue(
        new Error("service failed")
      );

      await expect(
        unitUnderTest.getAusdruckNiederschrift()
      ).rejects.toThrowError(new Error("service failed"));
    });
  });
});
