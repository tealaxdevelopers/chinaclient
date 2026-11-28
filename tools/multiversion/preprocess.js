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
const target = wantLegacy ? 'legacy' : 'port';
let files = 0;

function processFile(file) {
  const text = fs.readFileSync(file, 'utf8');
  if (!text.includes('//#')) return;
  const nl = text.includes('\r\n') ? '\r\n' : '\n';
  const lines = text.split(/\r?\n/);
  const out = [];
  const stack = [];
  const fail = (lineNo, message) => {
    throw new Error(`${file}:${lineNo}: ${message}`);
  };

  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    const t = line.trim();
    if (t.startsWith('//#if MC_')) {
      if (t !== '//#if MC_1_21_11' && t !== '//#if MC_26_1_2') {
        fail(i + 1, `unknown guard ${t}`);
      }
      stack.push({
        branch: t === '//#if MC_1_21_11' ? 'legacy' : 'port',
        hadElse: false,
      });
      continue;
    }
    if (t === '//#else') {
      if (!stack.length) fail(i + 1, '//#else without //#if');
      const frame = stack[stack.length - 1];
      if (frame.hadElse) fail(i + 1, 'duplicate //#else in one guard');
      frame.hadElse = true;
      frame.branch = frame.branch === 'legacy' ? 'port' : 'legacy';
      continue;
    }
    if (t === '//#endif') {
      if (!stack.length) fail(i + 1, '//#endif without //#if');
      stack.pop();
      continue;
    }
    // A nested guard is only active when every enclosing branch is active too;
    // checking just the top frame would leak lines through an inactive parent.
    if (stack.every(frame => frame.branch === target)) out.push(line);
  }
  if (stack.length) {
    fail(lines.length, `${stack.length} unclosed guard(s)`);
  }

  fs.writeFileSync(file, out.join(nl));
  files++;
}

function walk(dir) {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) walk(p);
    else if (/\.(java|json|accesswidener|ini|frag|vert|vsh|fsh|glsl)$/.test(e.name)) processFile(p);
  }
}

try {
  walk(root);
} catch (error) {
  console.error(`preprocess failed: ${error.message}`);
  process.exit(1);
}
console.log(`preprocessed ${files} files for ${version}`);
