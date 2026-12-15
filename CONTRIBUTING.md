# Contributing

Run `bash verify.sh` before proposing changes. Include a minimal reproducer for each behavioral fix. Update [test/Checks.java](test/Checks.java) and describe the effect on memory use and running time.

A synchronized cache of opaque byte arrays. Flushes run under the lock and backing store callbacks must not reenter the cache. Clients must close every lease.
