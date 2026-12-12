# Pack, audio-verification, backup, and acceptance models have persisted identities.
# Keep model names while still letting R8 optimize reachable code and remove unused models.
# kotlinx.serialization supplies consumer rules for reflective Companion and serializer lookup.
-keep,allowshrinking,allowoptimization @kotlinx.serialization.Serializable class dev.russiancompanion.**

# PhraseAllowlist reads d7b-phrase-allowlist.txt as a Java resource relative to its own package, so its name and
# package must survive R8 (optimized phone build, -PphoneOptimized=true).
-keep class dev.russiancompanion.v2.curriculum.PhraseAllowlist { *; }
