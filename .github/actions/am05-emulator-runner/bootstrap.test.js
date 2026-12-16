"use strict";

const assert = require("node:assert/strict");
const test = require("node:test");
const path = require("node:path");
const { installProductionDependencies, run } = require("./bootstrap");

test("installs lockfile dependencies in the action directory", () => {
  let invocation;
  installProductionDependencies((command, args, options) => {
    invocation = { command, args, options };
    return { status: 0, signal: null };
  });

  assert.equal(invocation.command, process.platform === "win32" ? "npm.cmd" : "npm");
  assert.deepEqual(invocation.args, ["ci", "--omit=dev"]);
  assert.equal(invocation.options.cwd, path.dirname(require.resolve("./bootstrap")));
  assert.equal(invocation.options.stdio, "inherit");
});

test("does not load the runner when dependency installation fails", () => {
  let runnerLoaded = false;
  assert.throws(
    () => {
      run(
        () => ({ status: 1, signal: null }),
        () => {
          runnerLoaded = true;
        },
      );
    },
    /npm ci --omit=dev terminó con código 1/,
  );

  assert.equal(runnerLoaded, false);
});

test("loads the runner only after dependencies are installed", () => {
  const sequence = [];
  run(
    () => {
      sequence.push("install");
      return { status: 0, signal: null };
    },
    () => sequence.push("runner"),
  );

  assert.deepEqual(sequence, ["install", "runner"]);
});
