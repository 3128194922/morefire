package com.morefire.kubejs.block;

import com.morefire.FireDefinition;
import com.morefire.MoreFireRegistry;
import dev.latvian.mods.kubejs.block.BlockBuilder;
import net.minecraft.world.level.block.Block;

public final class MoreFireBlockBuilder extends BlockBuilder {
    private float fireDamage = 1.0F;
    private boolean canBurn = true;
    private int definitionColor = com.morefire.FireColor.DEFAULT;

    public MoreFireBlockBuilder(net.minecraft.resources.ResourceLocation id) {
        super(id);
    }

    public MoreFireBlockBuilder fireDamage(double value) {
        fireDamage = Math.max(0.0F, (float) value);
        return this;
    }

    public MoreFireBlockBuilder canBurn(boolean value) {
        canBurn = value;
        return this;
    }

    public MoreFireBlockBuilder definitionColor(Object value) {
        definitionColor = value instanceof Number number ? number.intValue() & 0xFFFFFF : com.morefire.FireColor.parse(String.valueOf(value));
        return this;
    }

    @Override
    public Block createObject() {
        MoreFireBlock block = new MoreFireBlock(createProperties().noCollission().noOcclusion().replaceable(), fireDamage, canBurn);
        FireDefinition definition = new FireDefinition(id, block, fireDamage)
                .setDefinitionColor(definitionColor)
                .setEntityFireColor(definitionColor);
        MoreFireRegistry.registerDefinition(definition);
        return block;
    }
}
