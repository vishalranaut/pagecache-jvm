# Storage

## Goal

Protect hot pages from sequential scans.

## Decision

Place new pages in probation and promote them to a protected segment on a second access. Demote by recency and evict unpinned probationary entries first. Dirty pages are written before removal, so a failed write leaves the page accessible. Leases release pins on close.

## Constraints

A synchronized cache of opaque byte arrays. Flushes run under the lock and backing store callbacks must not reenter the cache. Clients must close every lease.

## Verification

Pin pages during eviction, then simulate a failed write and check that dirty data survives for another attempt. Run [the checks](../test/Checks.java) with `bash verify.sh`. The optional `bash benchmark.sh` measures the full verification cycle, including tool startup and compilation where applicable.
