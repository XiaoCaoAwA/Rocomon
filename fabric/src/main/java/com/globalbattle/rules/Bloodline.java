package com.globalbattle.rules;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.api.moves.Moves;
import com.globalbattle.data.ModeDataPacks;
import com.google.gson.JsonObject;
import java.util.*;
import java.util.regex.Pattern;
import java.nio.charset.StandardCharsets;

public record Bloodline(String type,String move) {
    public static final String PREFIX="rocomon-bloodline-";
    public static final List<String> TYPES=List.of("roconormal","rocograss","rocofire","rocowater","rocolight","rocoground","rocoice","rocodragon","rocoelectric","rocopoison","rocobug","rocofight","rocofly","rococute","rocoghost","rocodark","rocomachine","rocomagic");
    private static final Pattern TYPE=Pattern.compile("(?m)^\\s*type\\s*:\\s*['\"](roco[a-z]+)['\"]");
    public static JsonObject index(JsonObject moves) {
        JsonObject out=new JsonObject();
        for(var e:moves.entrySet()){
            String body=e.getValue().getAsString();
            var m=TYPE.matcher(body);
            if(!RocoMoveGate.signature(e.getKey()) && !e.getKey().equals("yuanlichongji") && !e.getKey().equals("jueneng") && m.find() && TYPES.contains(m.group(1)) && body.contains("rocoEnergy") &&
               !body.matches("(?s).*rocoBattleSide\\s*:\\s*['\"]vanilla['\"].*") &&
               !com.globalbattle.ban.RocoBanlist.current().bannedMove(e.getKey()))
                out.addProperty(e.getKey(),m.group(1));
        }
        return out;
    }
    public static String primary(Pokemon p,ModeProfileResolver.Profile profile) {
        String raw=profile.types().isEmpty()?p.getPrimaryType().getName():profile.types().getFirst();
        return rocoType(raw);
    }

    public static String rocoType(String raw) {
        if(raw==null)return "";
        String id=raw.substring(raw.lastIndexOf(':')+1).trim().toLowerCase(Locale.ROOT);
        if(id.startsWith("roco")) id=id.substring(4);
        return switch(id){
            case "fighting" -> "rocofight";
            case "flying" -> "rocofly";
            case "fairy" -> "rococute";
            case "steel" -> "rocomachine";
            case "psychic" -> "rocomagic";
            case "rock" -> "rocolight";
            default -> TYPES.contains("roco"+id)?"roco"+id:"";
        };
    }
    private static String profileId(Pokemon p){
        return ModeProfileResolver.formId(p.getSpecies().getResourceIdentifier().getPath(), p.getForm().getName());
    }
    public static Bloodline of(Pokemon p){
        var special=Pollution.special(p);
        if(special!=null)return special;
        var profile=ModeProfileResolver.roco(profileId(p));
        String type=primary(p,profile);
        for(String a:p.getAspects())if(a.startsWith(PREFIX)&&TYPES.contains(a.substring(PREFIX.length()))) {
            type=a.substring(PREFIX.length());
            break;
        }
        return resolve(p,profile,type);
    }
    /** Evaluate a candidate using the same individual and rules as the active bloodline. */
    public static Bloodline preview(Pokemon p,String type){
        if(!TYPES.contains(type))throw new IllegalArgumentException("Unknown bloodline: "+type);
        return resolve(p,ModeProfileResolver.roco(profileId(p)),type);
    }
    private static Bloodline resolve(Pokemon p,ModeProfileResolver.Profile profile,String type){
        String chosen="";
        UUID best=null;
        var index=ModeDataPacks.bloodlineTypes();
        for(String id:ModeDataPacks.bloodlineMoves(profile.species(),type)){
            if(!index.has(id) || !type.equals(index.get(id).getAsString()) || profile.moves().contains(id) || Moves.getByName(id)==null)continue;
            UUID score=UUID.nameUUIDFromBytes((p.getUuid()+"/"+type+"/"+id).getBytes(StandardCharsets.UTF_8));
            if(best==null || score.compareTo(best)>0){best=score;chosen=id;}
        }
        return new Bloodline(type,chosen);
    }
    public boolean canUseWish() {
        // A rolled skill never gives a non-elemental bloodline a wish type.
        return TYPES.contains(type);
    }
    public static boolean exclusive(Pokemon p,String id){
        return id!=null && !id.isEmpty() && (ModeDataPacks.bloodlineTypes().has(id) || RocoMoveGate.signature(id))
            && !ModeProfileResolver.pokemon(profileId(p)).moves().contains(id)
            && of(p).move().equals(id);
    }
}
