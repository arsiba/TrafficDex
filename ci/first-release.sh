#!/usr/bin/env bash
# Run from a trusted checkout on the machine that will keep the signing key.
set +x
set -euo pipefail
umask 077
unset GH_DEBUG GH_REPO
export GH_HOST=github.com
repo=arsiba/TrafficDex
tag=v0.1.0
alias_name=trafficdex
store="$HOME/.keystores/trafficdex.jks"
state="$store.first-release"
names=(CITS_RELEASE_STORE_PASSWORD CITS_RELEASE_KEY_PASSWORD CITS_RELEASE_KEY_ALIAS CITS_RELEASE_STORE_BASE64)
die() { printf '%s\n' "$*" >&2; exit 1; }
for tool in git gh keytool base64 sha256sum; do
    command -v "$tool" >/dev/null || die "Bitte zuerst $tool installieren."
done
cd "$(dirname "$0")/.."
commit=$(git rev-parse --verify HEAD)
git diff --quiet HEAD -- || die "Bitte mit einem unveränderten Checkout starten."
grep -Fxq "        versionName = '${tag#v}'" app/build.gradle || die "Dieses Skript gilt nur für $tag."
if ! gh auth status --hostname github.com >/dev/null 2>&1; then
    gh auth login --hostname github.com --git-protocol https --web
fi
api="repos/$repo"
check_target() {
    local main tags
    main=$(gh api "$api/commits/main" --jq .sha)
    [[ "$main" == "$commit" ]] || die 'Dieser Checkout entspricht nicht dem aktuellen main.'
    tags=$(gh api --paginate "$api/tags?per_page=100" --jq '.[].name')
    [[ -z "$tags" ]] || die 'Tags vorhanden. Dieser Assistent ist nur für den ersten Release.'
}
list_secrets() {
    gh api --paginate "$api/actions/secrets?per_page=100" --jq '.secrets[].name'
}
check_target
existing=$(list_secrets)
[[ ! -L "$HOME/.keystores" && ! -L "$store" && ! -L "$state" ]] || die 'Verknüpfungen im Schlüsselpfad werden nicht unterstützt.'
if [[ -f "$state" && -f "$store" ]]; then
    # A previous invocation may have uploaded only some secrets.
    [[ "$(cat "$state")" == "$(sha256sum < "$store")" ]] || die 'Keystore hat sich geändert.'
    echo 'Fortsetzung mit demselben lokalen Schlüssel. Vorhandene Secrets bleiben erhalten.'
else
    [[ ! -e "$state" && ! -e "$store" ]] || die 'Bestehender Keystore bleibt unverändert.'
    for name in "${names[@]}"; do
        if grep -Fxq "$name" <<< "$existing"; then die "Abbruch. $name existiert bereits."; fi
    done
fi
echo "Erste Veröffentlichung von $repo $tag auf Commit $commit."
echo "Speichere ein neues, langes Passwort im Passwortmanager. Sichere anschließend $store."
unset pass confirm
IFS= read -rs -p 'Keystore-Passwort (mind. 20 ASCII-Zeichen): ' pass
echo
[[ ${#pass} -ge 20 ]] || die 'Passwort zu kurz.'
LC_ALL=C grep -Eq '^[!-~]+$' <<< "$pass" || die 'Bitte nur druckbare ASCII-Zeichen ohne Leerzeichen verwenden.'
if [[ ! -e "$store" ]]; then
    IFS= read -rs -p 'Passwort wiederholen: ' confirm
    echo
    [[ "$pass" == "$confirm" ]] || die 'Die Passwörter stimmen nicht überein.'
    unset confirm
    mkdir -p "$HOME/.keystores"
    work=$(mktemp -d "$HOME/.keystores/.trafficdex.XXXXXXXX")
    trap 'rm -rf -- "$work"' EXIT
    TD_PASSWORD="$pass" keytool -genkeypair -storetype JKS -keystore "$work/new.jks" \
        -storepass:env TD_PASSWORD -keypass:env TD_PASSWORD -alias "$alias_name" \
        -keyalg RSA -keysize 4096 -validity 36500 -dname CN=TrafficDex
    ln "$work/new.jks" "$store"
    sha256sum < "$store" > "$state"
fi
# Verify both passwords without printing the key or writing a request to disk.
TD_PASSWORD="$pass" keytool -certreq -keystore "$store" -storetype JKS -alias "$alias_name" \
    -storepass:env TD_PASSWORD -keypass:env TD_PASSWORD >/dev/null
for name in "${names[@]}"; do
    if grep -Fxq "$name" <<< "$existing"; then continue; fi
    case "$name" in
        CITS_RELEASE_STORE_BASE64) base64 -w 0 "$store" ;;
        CITS_RELEASE_KEY_ALIAS) printf %s "$alias_name" ;;
        *) printf %s "$pass" ;;
    esac | gh secret set "$name" --repo "$repo"
done
unset pass
saved=$(list_secrets)
for name in "${names[@]}"; do
    grep -Fxq "$name" <<< "$saved" || die "Secret fehlt. $name"
done
check_target
gh api --method POST "$api/git/refs" -f ref="refs/tags/$tag" -f sha="$commit" --silent
rm -f -- "$state"
echo "Tag $tag erstellt. Build unter https://github.com/$repo/actions"
echo "Nach erfolgreicher Signatur unter https://github.com/$repo/releases/tag/$tag"
echo "Jetzt $store und das Passwort getrennt sichern."
