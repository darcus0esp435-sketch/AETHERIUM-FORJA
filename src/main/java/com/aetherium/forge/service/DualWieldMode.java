package com.aetherium.forge.service;
public enum DualWieldMode {
 NONE(0), MAIN_HAND_PAIR(1), OFF_HAND_SINGLE(2), OFF_HAND_PAIR(3);
 private final byte protocolId;
 DualWieldMode(int id){protocolId=(byte)id;}
 public byte protocolId(){return protocolId;}
 public static DualWieldMode fromProtocolId(byte id){for(DualWieldMode m:values())if(m.protocolId==id)return m;return NONE;}
}