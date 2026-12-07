#!/usr/bin/env node
// Cross-checks a preprocessed source tree against the metadata that ships it.
// Usage: node validate.js <java-root> <resources-root>
//
// Catches the class of failure where a file is deleted or guard-stripped but
// its registration stays behind: Mixin then aborts the whole client at startup
// with "The specified mixin was not found" instead of a build error.
const fs = require('fs');
const path = require('path');

const javaRoot = process.argv[2];
const resourcesRoot = process.argv[3];
if (!javaRoot || !resourcesRoot) {
  console.error('usage: node validate.js <java-root> <resources-root>');
  process.exit(2);
}

const failures = [];

function readJson(file) {
  try {
    return JSON.parse(fs.readFileSync(file, 'utf8'));
  } catch (error) {
    failures.push(`${file}: invalid JSON: ${error.message}`);
    return null;
  }
}

function walk(dir, out) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) walk(full, out);
    else if (entry.name.endsWith('.java')) out.add(full);
  }
  return out;
}

// Every mixin listed in the config must exist after preprocessing.
const mixinConfigFile = path.join(resourcesRoot, 'cnclient.mixins.json');
if (fs.existsSync(mixinConfigFile)) {
  const mixinConfig = readJson(mixinConfigFile);
  if (mixinConfig && typeof mixinConfig.package === 'string') {
    const packageDir = path.join(javaRoot, ...mixinConfig.package.split('.'));
    const available = fs.existsSync(packageDir)
      ? new Set([...walk(packageDir, new Set())].map((file) => path.basename(file, '.java')))
      : new Set();
    const listed = Array.isArray(mixinConfig.mixins) ? mixinConfig.mixins : [];
    const seen = new Set();
    for (const name of listed) {
      if (seen.has(name)) failures.push(`${mixinConfigFile}: duplicate mixin entry '${name}'`);
      seen.add(name);
      if (!available.has(name)) {
        failures.push(`${mixinConfigFile}: mixin '${name}' is listed but ${mixinConfig.package}.${name} does not exist for this version`);
      }
    }
  }
}

// Entry points and the mixin plugin must exist in the compiled source set.
const modMetadataFile = path.join(resourcesRoot, 'fabric.mod.json');
if (fs.existsSync(modMetadataFile)) {
  const metadata = readJson(modMetadataFile);
  if (metadata && metadata.entrypoints && typeof metadata.entrypoints === 'object') {
    for (const [key, values] of Object.entries(metadata.entrypoints)) {
      for (const value of Array.isArray(values) ? values : [values]) {
        const className = typeof value === 'string' ? value : value && value.value;
        if (typeof className !== 'string') continue;
        const classFile = path.join(javaRoot, ...className.split('.')) + '.java';
        if (!fs.existsSync(classFile)) {
          failures.push(`${modMetadataFile}: entrypoint '${key}' references missing class ${className}`);
        }
      }
    }
  }
}

const mixinConfigForPlugin = fs.existsSync(mixinConfigFile) ? readJson(mixinConfigFile) : null;
if (mixinConfigForPlugin && typeof mixinConfigForPlugin.plugin === 'string') {
  const pluginFile = path.join(javaRoot, ...mixinConfigForPlugin.plugin.split('.')) + '.java';
  if (!fs.existsSync(pluginFile)) {
    failures.push(`${mixinConfigFile}: mixin plugin ${mixinConfigForPlugin.plugin} does not exist`);
  }
}

if (failures.length > 0) {
  console.error('multiversion validation failed:');
  for (const failure of failures) console.error('  - ' + failure);
  process.exit(1);
}
console.log('multiversion metadata OK');
