#!/usr/bin/env bash
# Points git at the versioned hooks in .githooks/.
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
git config core.hooksPath .githooks
chmod +x .githooks/*
echo "Git hooks installed (core.hooksPath=.githooks)."
