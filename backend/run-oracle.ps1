param(
    [string]$DbUrl = "jdbc:oracle:thin:@//localhost:1521/XEPDB1",
    [string]$DbUser = "INSURANCE",
    [switch]$OtlpEnabled
)

$Password = Read-Host "Passwort für Oracle-Benutzer $DbUser" -AsSecureString
$BSTR = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($Password)
$PlainPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($BSTR)
[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($BSTR)

if ([string]::IsNullOrWhiteSpace($PlainPassword)) {
    throw "Das Oracle-Passwort darf nicht leer sein."
}

$env:DB_URL = $DbUrl
$env:DB_USER = $DbUser
$env:DB_PASSWORD = $PlainPassword
$env:OTLP_METRICS_ENABLED = if ($OtlpEnabled) { "true" } else { "false" }
$env:OTEL_ENABLED = if ($OtlpEnabled) { "true" } else { "false" }
$env:OTLP_TRACING_ENDPOINT = "http://localhost:4318/v1/traces"

try {
    Write-Host "Starte die Anwendung mit Oracle XE $DbUrl und OTLP=$env:OTLP_METRICS_ENABLED ..."
    & .\mvnw.cmd spring-boot:run
    exit $LASTEXITCODE
}
finally {
    Remove-Item Env:DB_URL, Env:DB_USER, Env:DB_PASSWORD, Env:OTLP_METRICS_ENABLED, Env:OTEL_ENABLED, Env:OTLP_TRACING_ENDPOINT -ErrorAction SilentlyContinue
}
