import type { Kandidat } from "@/types/wahlvorschlaege/Kandidat.ts";
import type { Wahlvorschlag } from "@/types/wahlvorschlaege/Wahlvorschlag.ts";
import type { Meta, StoryObj } from "@storybook/vue3-vite";

import { useWahlvorschlaegeTestDataFactory } from "@tests/utils/wahlvorschlaege/WahlvorschlaegeTestDataFactory.ts";
import { computed } from "vue";

import TheStimmzettelCommandProcessingTextField from "@/components/dse/stimmzettelerfassung/TheStimmzettelCommandProcessingTextField.vue";
import { useStimmzettelManager } from "@/composables/dse/stimmzettelerfassung/stimmzettelManager.ts";

type StoryArgs = Omit<
  InstanceType<typeof TheStimmzettelCommandProcessingTextField>["$props"],
  "stimmzettelManager"
>;

const meta = {
  component: TheStimmzettelCommandProcessingTextField,
  render: (args) => ({
    components: { TheStimmzettelCommandProcessingTextField },
    setup() {
      const stimmzettelManager = useStimmzettelManager(
        computed(() => 1),
        create5WahlvorschlaegeWith10KandidatenEach(),
        "wahlID"
      );
      return { args, stimmzettelManager };
    },
    template: `
      <TheStimmzettelCommandProcessingTextField
        v-bind="args"
        :stimmzettel-manager="stimmzettelManager"
      />
    `,
  }),
} satisfies Meta<StoryArgs>;

export default meta;
type Story = StoryObj<StoryArgs>;

const { prepareWahlvorschlag, prepareKandidat } =
  useWahlvorschlaegeTestDataFactory();

function create5WahlvorschlaegeWith10KandidatenEach() {
  const result: Wahlvorschlag[] = [];
  for (let iWahlvorschlag = 1; iWahlvorschlag <= 5; iWahlvorschlag++) {
    const kandidaten: Kandidat[] = [];
    for (let iKandidat = 1; iKandidat <= 10; iKandidat++) {
      kandidaten.push(
        prepareKandidat()
          .anzahlNennungen(3)
          .direktkandidat(false)
          .listenposition(iKandidat)
          .identifikator(`${iKandidat}`)
          .einzelbewerber(true)
          .name(`Kandidat ${iKandidat}`)
          .tabellenSpalteInNiederschrift(1)
          .build()
      );
    }

    result.push(
      prepareWahlvorschlag()
        .kurzname(`W${iWahlvorschlag}`)
        .ordnungszahl(iWahlvorschlag)
        .identifikator(`${iWahlvorschlag}`)
        .kandidaten(kandidaten)
        .build()
    );
  }

  return result;
}

/**
 * Es gibt 5 Wahlvorschläge mit je 10 Kandidaten die jeweils 3 Nennungen haben
 */
export const Default: Story = {
  args: {
    disabled: false,
  },
};
