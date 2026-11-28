package com.frontiermilitary.worldgen;

import com.frontiermilitary.FrontierMilitary;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModStructures {
    public static final DeferredRegister<StructureType<?>> TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, FrontierMilitary.MODID);
    public static final DeferredRegister<StructurePieceType> PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, FrontierMilitary.MODID);

    public static final RegistryObject<StructureType<FMStructure>> FM_STRUCTURE = TYPES.register("fm_structure",
            () -> (StructureType<FMStructure>) () -> FMStructure.CODEC);
    public static final RegistryObject<StructurePieceType> PIECE = PIECES.register("fm_piece",
            () -> (StructurePieceType.ContextlessType) FMPiece::new);

    private ModStructures() {}

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        PIECES.register(bus);
    }
}
