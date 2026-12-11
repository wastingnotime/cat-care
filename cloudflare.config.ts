import { bindings, defineConfig, triggers } from "cf/config";

export default defineConfig({
  accountId: "1ae390f76f0a4b24c47f58f6e1c0e9b4",
  worker: {
    name: "cat-care-public-site",
    entrypoint: "./src/index.ts",
    compatibilityDate: "2026-11-10",
    observability: { enabled: true, traces: { enabled: true } },
    assets: {
      htmlHandling: "auto-trailing-slash",
      runWorkerFirst: true,
    },
    env: {
      ASSETS: bindings.assets(),
    },
    triggers: [
      triggers.fetch({
        pattern: "wastingnotime.org/cat-care",
        zone: "wastingnotime.org",
      }),
      triggers.fetch({
        pattern: "wastingnotime.org/cat-care/*",
        zone: "wastingnotime.org",
      }),
    ],
  },
});
