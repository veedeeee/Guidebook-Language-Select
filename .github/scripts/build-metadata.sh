#!/usr/bin/env bash
set -euo pipefail

property() {
  local name=$1
  local value
  value=$(sed -n "s/^${name}=//p" gradle.properties)
  if [[ ! "$value" =~ ^[a-zA-Z0-9][a-zA-Z0-9._-]*$ ]]; then
    printf 'Missing or invalid Gradle property: %s\n' "$name" >&2
    return 1
  fi
  printf '%s\n' "$value"
}

version=$(property version)
mod_id=$(property mod_id)
forge_game_version=$(property forge_minecraft_version)
neoforge_game_version=$(property neoforge_minecraft_version)

if [[ -n "${RELEASE_TAG:-}" ]]; then
  if [[ ! "$RELEASE_TAG" =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ || "$RELEASE_TAG" != "v$version" ]]; then
    printf 'Release tag %s must be vMAJOR.MINOR.PATCH and match Gradle version %s.\n' "$RELEASE_TAG" "$version" >&2
    exit 1
  fi
  if ! git merge-base --is-ancestor HEAD refs/remotes/origin/master; then
    printf 'Release tag %s must point to a commit on master.\n' "$RELEASE_TAG" >&2
    exit 1
  fi
fi

{
  printf 'version=%s\n' "$version"
  printf 'forge_game_version=%s\n' "$forge_game_version"
  printf 'neoforge_game_version=%s\n' "$neoforge_game_version"
  printf 'forge_file=%s-forge-%s-%s.jar\n' "$mod_id" "$forge_game_version" "$version"
  printf 'neoforge_file=%s-neoforge-%s-%s.jar\n' "$mod_id" "$neoforge_game_version" "$version"
} >> "$GITHUB_OUTPUT"
