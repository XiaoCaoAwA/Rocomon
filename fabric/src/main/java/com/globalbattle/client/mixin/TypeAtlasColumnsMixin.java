package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.TypeIcon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({TypeIcon.class})
public class TypeAtlasColumnsMixin {
   @ModifyConstant(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;)V"},
      constant = {@Constant(
   intValue = 18,
   ordinal = 1
)}
   )
   private int globalbattle$atlasColsBig(int v) {
      return 36;
   }

   @ModifyConstant(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;)V"},
      constant = {@Constant(
   intValue = 18,
   ordinal = 2
)}
   )
   private int globalbattle$atlasColsSmall(int v) {
      return 36;
   }
}
