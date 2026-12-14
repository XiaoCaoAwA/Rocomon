package com.globalbattle.rules;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.api.moves.Moves;
import com.globalbattle.data.ModeDataPacks;
import com.google.gson.JsonObject;
import java.util.*;
import java.util.regex.Pattern;
import java.nio.charset.StandardCharsets;

public record Bloodline(String type,String move) {
    public static final List<String> TYPES=List.of("roconormal","rocograss","rocofire","rocowater","rocolight","rocoground","rocoice","rocodragon","rocoelectric","rocopoison","rocobug","rocofight","rocofly","rococute","rocoghost","rocodark","rocomachine","rocomagic");
    private static final Pattern TYPE=Pattern.compile("(?m)^\\s*type\\s*:\\s*['\"](roco[a-z]+)['\"]");
    public static JsonObject index(JsonObject moves) {
        JsonObject out=new JsonObject();
        for(var e:moves.entrySet()){
            String body=e.getValue().getAsString();
            var m=TYPE.matcher(body);
            if(m.find() && TYPES.contains(m.group(1)) && body.contains("rocoEnergy") &&
               !body.matches("(?s).*rocoBattleSide\\s*:\\s*['\"]vanilla['\"].*") &&
               !com.globalbattle.ban.RocoBanlist.current().bannedMove(e.getKey()))
                out.addProperty(e.getKey(),m.group(1));
        }
        return out;
    }
    public static String primary(Pokemon p,ModeProfileResolver.Profile profile) {
        String raw=profile.types().isEmpty()?p.getPrimaryType().getName():profile.types().getFirst();
        String id=raw.toLowerCase(Locale.ROOT);
        if(TYPES.contains(id))return id;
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
    public static Bloodline of(Pokemon p){
        var profile=ModeProfileResolver.roco(p.getSpecies().getResourceIdentifier().getPath());
        String type=primary(p,profile);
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
    public static boolean exclusive(Pokemon p,String id){
        return id!=null && !id.isEmpty() && ModeDataPacks.bloodlineTypes().has(id)
            && !ModeProfileResolver.pokemon(p.getSpecies().getResourceIdentifier().getPath()).moves().contains(id)
            && of(p).move().equals(id);
    }
}
