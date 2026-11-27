#!/usr/bin/env node
// Strips version-guarded blocks from a copy of the shared source tree.
// Usage: node preprocess.js <src-root> <26.1.2|1.21.11>
const fs = require('fs');
const path = require('path');

const root = process.argv[2];
const version = process.argv[3];
if (!root || !['26.1.2', '1.21.11'].includes(version)) {
  console.error('usage: node preprocess.js <src-root> <26.1.2|1.21.11>');
  process.exit(2);
}
const wantLegacy = version === '1.21.11';
let files = 0;

function processFile(file) {
  const text = fs.readFileSync(file, 'utf8');
  if (!text.includes('//#if MC_')) return;
  const nl = text.includes('\r\n') ? '\r\n' : '\n';
  const lines = text.split(/\r?\n/);
  const out = [];
  const stack = [];
  for (const line of lines) {
    const t = line.trim();
    if (t === '//#if MC_1_21_11' || t === '//#if MC_26_1_2') {
      stack.push(t === '//#if MC_1_21_11' ? 'legacy' : 'port');
      continue;
    }
    if (t === '//#else') {
      if (stack.length) stack[stack.length - 1] = stack[stack.length - 1] === 'legacy' ? 'port' : 'legacy';
      continue;
    }
    if (t === '//#endif') {
      stack.pop();
      continue;
    }
    const active = stack.length === 0 || stack[stack.length - 1] === (wantLegacy ? 'legacy' : 'port');
    if (active) out.push(line);
  }
  fs.writeFileSync(file, out.join(nl));
  files++;
}

function walk(dir) {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) walk(p);
    else if (/\.(java|json|accesswidener|ini|frag|vert)$/.test(e.name)) processFile(p);
  }
}
walk(root);
console.log(`preprocessed ${files} files for ${version}`);
