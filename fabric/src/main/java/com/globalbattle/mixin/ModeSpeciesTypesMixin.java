package com.globalbattle.mixin;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.pokemon.Species;
import com.globalbattle.rules.ModeProfileResolver;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Species.class)
public abstract class ModeSpeciesTypesMixin {
 @Inject(method="getPrimaryType",at=@At("RETURN"),cancellable=true,remap=false,require=0)
 private void rocomon$modePrimary(CallbackInfoReturnable<ElementalType> cir){
  var key = ((Species)(Object)this).getResourceIdentifier();
  if (!"cobblemon".equals(key.getNamespace()) && com.globalbattle.rules.ChromaRoll.supported(key.getPath(),"",java.util.Set.of())) return;
  String id=key.getPath();
  java.util.List<String> want=ModeProfileResolver.types(id);
  if(!want.isEmpty()) { ElementalType t=resolve(want.get(0)); if(t!=null){cir.setReturnValue(t);return;} }
 }
 @Inject(method="getSecondaryType",at=@At("RETURN"),cancellable=true,remap=false,require=0)
 private void rocomon$modeSecondary(CallbackInfoReturnable<ElementalType> cir){
  var key = ((Species)(Object)this).getResourceIdentifier();
  if (!"cobblemon".equals(key.getNamespace()) && com.globalbattle.rules.ChromaRoll.supported(key.getPath(),"",java.util.Set.of())) return;
  String id=key.getPath();
  java.util.List<String> want=ModeProfileResolver.types(id);
  if(want.isEmpty()) return;
  if(want.size()>1) { ElementalType t=resolve(want.get(1)); if(t!=null){cir.setReturnValue(t);return;} }
  cir.setReturnValue(null);
 }
 private static ElementalType resolve(String id){ for(ElementalType t:ElementalTypes.all()) if(t.getName().equalsIgnoreCase(id)||t.getName().equalsIgnoreCase("roco"+id))return t;return null;}
 @Inject(method="getTypes",at=@At("RETURN"),cancellable=true,remap=false,require=0)
 private void rocomon$modeTypes(CallbackInfoReturnable<List<ElementalType>> cir){
  List<ElementalType> base=cir.getReturnValue(); if(base==null||base.isEmpty()) return;
  var key = ((Species)(Object)this).getResourceIdentifier();
  if (!"cobblemon".equals(key.getNamespace()) && com.globalbattle.rules.ChromaRoll.supported(key.getPath(),"",java.util.Set.of())) return;
  String id=key.getPath(); List<String> want=ModeProfileResolver.types(id); if(want.isEmpty()) return;
  java.util.List<ElementalType> out=new java.util.ArrayList<>();
  for(String n:want) for(ElementalType t:ElementalTypes.all())
   if(t.getName().equalsIgnoreCase(n) || t.getName().equalsIgnoreCase("roco"+n)) { out.add(t); break; }
  if(!out.isEmpty()) {

   cir.setReturnValue(out);
  }
 }
}

