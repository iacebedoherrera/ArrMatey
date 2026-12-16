"use strict";

const { spawnSync } = require("node:child_process");

function installProductionDependencies(spawn = spawnSync) {
  const command = process.platform === "win32" ? "npm.cmd" : "npm";
  const result = spawn(command, ["ci", "--omit=dev"], {
    cwd: __dirname,
    stdio: "inherit",
    shell: process.platform === "win32",
  });

  if (result.error) {
    throw new Error(`No se pudieron instalar las dependencias del runner: ${result.error.message}`);
  }
  if (result.status !== 0) {
    const reason = result.signal ? `señal ${result.signal}` : `código ${result.status ?? "desconocido"}`;
    throw new Error(`npm ci --omit=dev terminó con ${reason}`);
  }
}

function run(spawn = spawnSync, loadRunner = () => require("./lib/main")) {
  installProductionDependencies(spawn);
  loadRunner();
}

if (require.main === module) {
  try {
    run();
  } catch (error) {
    console.error(error instanceof Error ? error.message : String(error));
    process.exitCode = 1;
  }
}

module.exports = { installProductionDependencies, run };
