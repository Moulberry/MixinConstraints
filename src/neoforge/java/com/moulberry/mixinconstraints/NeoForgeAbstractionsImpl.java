package com.moulberry.mixinconstraints;

import com.moulberry.mixinconstraints.util.Abstractions;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.Restriction;

public abstract class NeoForgeAbstractionsImpl extends Abstractions {
    private final String minFmlVersion;
    private final String maxFmlVersion;

    protected NeoForgeAbstractionsImpl(String minFmlVersion, String maxFmlVersion) {
        this.minFmlVersion = minFmlVersion;
        this.maxFmlVersion = maxFmlVersion;
    }

    @Override
    protected String getModVersion(String modid) {
        IModFileInfo info = LoadingModList.get().getModFileById(modid);
        return info == null || info.getMods().isEmpty() ? null : info.versionString();
    }

    @Override
    protected boolean isVersionInRange(String version, String minVersion, String maxVersion, boolean minInclusive, boolean maxInclusive) {
        ArtifactVersion currentVersion = new DefaultArtifactVersion(version);
        ArtifactVersion min = minVersion == null ? null : new DefaultArtifactVersion(minVersion);
        ArtifactVersion max = maxVersion == null ? null : new DefaultArtifactVersion(maxVersion);

        if(min != null && max != null && min.compareTo(max) > 0) {
            throw new IllegalArgumentException("minVersion (" + minVersion + ") is greater than maxVersion (" + maxVersion + ")");
        }

        return new Restriction(min, minInclusive, max, maxInclusive).containsVersion(currentVersion);
    }

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    protected boolean canLoadAbstraction() {
        String implementationVersion = FMLLoader.class.getPackage().getImplementationVersion();

        if (implementationVersion != null) {
            return this.isVersionInRange(implementationVersion, this.minFmlVersion, this.maxFmlVersion, true, false);
        }

        return false;
    }
}
