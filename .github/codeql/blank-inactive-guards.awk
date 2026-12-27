# Blank out guard lines and branches inactive for Minecraft 26.1.2 so CodeQL can
# parse the shared source while line numbers stay identical to the repository.
# Used only by .github/workflows/codeql-src.yml on the CI checkout. The guard table
# mirrors tools/multiversion/MultiversionTool.java; the workflow fails on drift.
BEGIN {
  on["MC_1_21_11"] = 0; on["MC_1_21_8"] = 0; on["MC_1_21_5"] = 0
  on["MC_26_1_2"] = 1; on["MC_26_1"] = 0; on["MC_26_2"] = 0
}
FNR == 1 { depth = 0; hidden = 0 }
{
  eol = /\r$/ ? "\r" : ""
  t = $0; gsub(/^[ \t]+|[ \t\r]+$/, "", t)
  if (t ~ /^\/\/#if MC_/) {
    name = substr(t, 7)
    if (!(name in on)) { print "unknown guard " name " in " FILENAME > "/dev/stderr"; exit 1 }
    active[++depth] = on[name]; hidden += !active[depth]; print eol
  } else if (t == "//#else") {
    hidden += active[depth] ? 1 : -1; active[depth] = !active[depth]; print eol
  } else if (t == "//#endif") {
    hidden -= !active[depth]; depth--; print eol
  } else print (hidden ? eol : $0)
}
