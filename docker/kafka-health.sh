#!/usr/bin/env bash
set -euo pipefail

exec 3<>/dev/tcp/127.0.0.1/29092
# Kafka ApiVersions v0: 10-byte request body, correlation ID 1, empty client ID.
printf '\x00\x00\x00\x0a\x00\x12\x00\x00\x00\x00\x00\x01\x00\x00' >&3
# The 8-byte response header contains the frame length and the same correlation ID.
dd bs=8 count=1 iflag=fullblock status=none <&3 | od -An -tx1 | grep -Eq '([[:space:]][[:xdigit:]]{2}){4}[[:space:]]00 00 00 01$'
