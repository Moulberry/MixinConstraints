package com.moulberry.mixinconstraints;

import net.neoforged.fml.loading.FMLLoader;

public class NeoForgeV3AbstractionsImpl extends NeoForgeAbstractionsImpl {
    public NeoForgeV3AbstractionsImpl() {
        super(null, "10.0");
    }

    @Override
    protected boolean isDevEnvironment() {
        return !FMLLoader.isProduction();
    }
}
