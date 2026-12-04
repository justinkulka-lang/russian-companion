# Pack, audio-verification, backup, and acceptance models have persisted identities.
# Keep model names while still letting R8 optimize reachable code and remove unused models.
# kotlinx.serialization supplies consumer rules for reflective Companion and serializer lookup.
-keep,allowshrinking,allowoptimization @kotlinx.serialization.Serializable class dev.russiancompanion.**
