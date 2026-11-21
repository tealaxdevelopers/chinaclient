param(
    [Parameter(Mandatory=$true, Position=0)]
    [ValidateSet("1.21.11", "26.1.2")]
    [string]$Version,
    [switch]$Force
)

$argsList = @("tools/multiversion/switch.py", $Version)
if ($Force) { $argsList += "--force" }

python @argsList
