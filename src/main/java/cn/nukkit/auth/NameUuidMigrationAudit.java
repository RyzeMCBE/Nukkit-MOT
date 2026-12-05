package cn.nukkit.auth;

import cn.nukkit.network.encryption.EncryptionUtils;
import java.util.*;

public final class NameUuidMigrationAudit {
    private NameUuidMigrationAudit() {}
    public record Entry(String name, UUID source, String provenance) {}
    public record Candidate(Entry entry, UUID target) {}
    public record Report(List<Candidate> candidates, Set<UUID> conflictingTargets,
                         Set<UUID> ambiguousSources, Set<UUID> orphanProfiles,
                         Set<String> legacyFiles, List<String> invalidIndexKeys) {
        public boolean requiresReview() {
            return !conflictingTargets.isEmpty() || !ambiguousSources.isEmpty()
                    || !orphanProfiles.isEmpty() || !legacyFiles.isEmpty() || !invalidIndexKeys.isEmpty()
                    || candidates.stream().anyMatch(c -> !c.entry().source().equals(c.target()));
        }
    }

    public static Report preview(Collection<Entry> entries, Set<UUID> saved,
                                 Set<String> legacyFiles, Collection<String> invalidIndexKeys) {
        List<Candidate> candidates = new ArrayList<>();
        Map<UUID, UUID> targetOwners = new HashMap<>();
        Map<UUID, UUID> sourceTargets = new HashMap<>();
        Set<UUID> conflicts = new LinkedHashSet<>(), ambiguous = new LinkedHashSet<>();
        Set<UUID> orphans = new LinkedHashSet<>(saved);
        for (Entry entry : entries) {
            UUID target = EncryptionUtils.deriveOfflineIdentity(entry.name());
            candidates.add(new Candidate(entry, target));
            orphans.remove(entry.source());
            UUID previousOwner = targetOwners.putIfAbsent(target, entry.source());
            if (previousOwner != null && !previousOwner.equals(entry.source())) conflicts.add(target);
            UUID previousTarget = sourceTargets.putIfAbsent(entry.source(), target);
            if (previousTarget != null && !previousTarget.equals(target)) ambiguous.add(entry.source());
            if (!entry.source().equals(target) && saved.contains(target)) conflicts.add(target);
        }
        return new Report(List.copyOf(candidates), Set.copyOf(conflicts), Set.copyOf(ambiguous),
                Set.copyOf(orphans), Set.copyOf(legacyFiles), List.copyOf(invalidIndexKeys));
    }
}
