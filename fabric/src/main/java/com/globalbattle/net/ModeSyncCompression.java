package com.globalbattle.net;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;
public final class ModeSyncCompression {
 public static final int MAX_PACKED=1000000,MAX_RAW=16000000;
 public static byte[] encode(String text){
  byte[] raw=text.getBytes(StandardCharsets.UTF_8);if(raw.length>MAX_RAW)throw new IllegalArgumentException("Mode data exceeds decompressed limit");
  try{ByteArrayOutputStream out=new ByteArrayOutputStream();try(GZIPOutputStream gzip=new GZIPOutputStream(out)){gzip.write(raw);}byte[] packed=out.toByteArray();if(packed.length>MAX_PACKED)throw new IllegalArgumentException("Mode data exceeds compressed limit");return packed;}catch(IOException e){throw new IllegalArgumentException("Cannot compress mode data",e);}
 }
 public static String decode(byte[] packed){
  if(packed.length>MAX_PACKED)throw new IllegalArgumentException("Mode packet too large");
  try(GZIPInputStream gzip=new GZIPInputStream(new ByteArrayInputStream(packed))){byte[] raw=gzip.readNBytes(MAX_RAW+1);if(raw.length>MAX_RAW)throw new IllegalArgumentException("Mode data exceeds decompressed limit");return new String(raw,StandardCharsets.UTF_8);}catch(IOException e){throw new IllegalArgumentException("Invalid compressed mode data",e);}
 }
}
