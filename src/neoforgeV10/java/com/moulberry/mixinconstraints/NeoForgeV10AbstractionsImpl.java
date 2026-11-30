package com.moulberry.mixinconstraints;

import net.neoforged.fml.loading.FMLLoader;

public class NeoForgeV10AbstractionsImpl extends NeoForgeAbstractionsImpl {
    public NeoForgeV10AbstractionsImpl() {
        super("10.0", null);
    }

    @Override
    protected boolean isDevEnvironment() {
        FMLLoader loader = FMLLoader.getCurrentOrNull();
        if (loader == null)
            return false;

        return !loader.isProduction();
    }
}
