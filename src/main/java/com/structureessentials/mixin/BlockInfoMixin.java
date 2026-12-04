package com.structureessentials.mixin;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ConcurrentHashMap;

@Mixin(StructureTemplate.StructureBlockInfo.class)
public class BlockInfoMixin
{
    @Unique
    private final static ConcurrentHashMap<String, String> concurrentHashMap = new ConcurrentHashMap<>();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void onInit(final BlockPos p_74679_, final BlockState state, final CompoundTag nbt, final CallbackInfo ci)
    {
        if (nbt != null && state.is(Blocks.JIGSAW) && nbt.contains("final_state"))
        {
            String s = nbt.getString("final_state");
            if (concurrentHashMap.contains(s))
            {
                return;
            }

            try
            {
                BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s, true);
                if (concurrentHashMap.size() > 10000)
                {
                    concurrentHashMap.clear();
                }
                concurrentHashMap.put(s, s);
            }
            catch (CommandSyntaxException commandsyntaxexception)
            {
                throw new RuntimeException(commandsyntaxexception);
            }
        }
    }
}
