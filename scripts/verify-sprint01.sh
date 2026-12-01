#!/usr/bin/env bash
# Verificação do incremento Android Sprint 01; nenhum dado real deve ser usado.
set -u -o pipefail
device=0
if [[ $# -eq 1 && "$1" == --device ]]; then device=1
elif [[ $# -gt 0 ]]; then printf 'Uso: %s [--device]\n' "$0" >&2; exit 2; fi
root=$(git rev-parse --show-toplevel 2>/dev/null) || { echo 'Execute no repositório Git Android.' >&2; exit 2; }
cd "$root" || exit 2
[[ -f app/build.gradle.kts || -f app/build.gradle ]] || { echo 'Módulo Android app não encontrado.' >&2; exit 2; }
out=$(mktemp -d "${TMPDIR:-/tmp}/frotamax-s1.XXXXXX") || exit 2
summary="$out/resumo.txt"
echo "Evidências locais: $out"
{ printf 'Data UTC: '; date -u '+%Y-%m-%dT%H:%M:%SZ'; printf 'Commit: '; git rev-parse HEAD; printf 'Branch: '; git branch --show-current; if [[ -n $(git status --porcelain) ]]; then echo 'Árvore: contém alterações locais; resultados não atribuíveis apenas ao SHA'; else echo 'Árvore: limpa'; fi; java -version 2>&1; } | tee "$summary"
if [[ -f ./gradlew ]]; then gradle_cmd=(bash ./gradlew); elif command -v gradle >/dev/null 2>&1; then gradle_cmd=(gradle); else echo 'Gradle indisponível; nenhuma tarefa executada.' | tee -a "$summary"; exit 2; fi
fail=0
run_step() {
  local name=$1; shift
  printf '\n== %s ==\n' "$name"
  "$@" 2>&1 | tee "$out/$name.log"
  local result=$?
  if [[ "$result" -eq 0 ]]; then echo "$name: PASS (exit 0)" | tee -a "$summary";
  else printf '%s: FAIL (exit %s)\n' "$name" "$result" | tee -a "$summary"; fail=1; fi
  return 0
}
run_step gradle-version "${gradle_cmd[@]}" --version
run_step assembleDebug "${gradle_cmd[@]}" --no-daemon :app:assembleDebug
run_step testDebugUnitTest "${gradle_cmd[@]}" --no-daemon :app:testDebugUnitTest
run_step lintDebug "${gradle_cmd[@]}" --no-daemon :app:lintDebug
if [[ "$device" -eq 1 ]]; then
  adb_cmd=$(command -v adb 2>/dev/null || true)
  sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
  if [[ -z "$adb_cmd" && -n "$sdk" && -x "$sdk/platform-tools/adb" ]]; then adb_cmd="$sdk/platform-tools/adb"; fi
  if [[ -n "$adb_cmd" ]] && [[ $("$adb_cmd" devices 2>/dev/null | awk '$2=="device" {n++} END {print n+0}') -eq 1 ]]; then
    { printf 'Modelo: '; "$adb_cmd" shell getprop ro.product.model; printf 'API: '; "$adb_cmd" shell getprop ro.build.version.sdk; } >> "$summary" 2>&1
    run_step connectedDebugAndroidTest "${gradle_cmd[@]}" --no-daemon :app:connectedDebugAndroidTest
  else echo 'connectedDebugAndroidTest: NOT RUN — exigir exatamente um Android autorizado' | tee -a "$summary"; fail=1; fi
else echo 'connectedDebugAndroidTest: NOT RUN — execute novamente com --device' | tee -a "$summary"; fi
echo 'CA14: revisar também permissões do manifesto MESCLADO ou APK gerado; não basta o manifesto fonte.' | tee -a "$summary"
echo 'CA08/CA09: validar manualmente tela reduzida, teclado, toque, fonte ampliada e retorno.' | tee -a "$summary"
echo 'Relatórios: app/build/test-results/; app/build/reports/; app/build/outputs/androidTest-results/ (conforme AGP). Não publique dados sensíveis.' | tee -a "$summary"
echo "Resumo: $summary"
if [[ "$fail" -ne 0 ]]; then exit 1; fi
echo 'Etapas executadas sem falha; isto NÃO representa aceite integral da Sprint 01.'
