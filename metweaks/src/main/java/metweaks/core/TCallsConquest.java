package metweaks.core;

import static metweaks.core.ClassHandler.lastBackwards;
import static metweaks.core.ClassTransformer.coreprefix;
import static metweaks.core.ClassTransformer.log;
import static org.objectweb.asm.Opcodes.ACC_PUBLIC;
import static org.objectweb.asm.Opcodes.ALOAD;
import static org.objectweb.asm.Opcodes.ARETURN;
import static org.objectweb.asm.Opcodes.ASTORE;
import static org.objectweb.asm.Opcodes.DUP;
import static org.objectweb.asm.Opcodes.FRETURN;
import static org.objectweb.asm.Opcodes.FSTORE;
import static org.objectweb.asm.Opcodes.GETFIELD;
import static org.objectweb.asm.Opcodes.GETSTATIC;
import static org.objectweb.asm.Opcodes.IFEQ;
import static org.objectweb.asm.Opcodes.IFNE;
import static org.objectweb.asm.Opcodes.ILOAD;
import static org.objectweb.asm.Opcodes.INSTANCEOF;
import static org.objectweb.asm.Opcodes.INVOKESPECIAL;
import static org.objectweb.asm.Opcodes.INVOKESTATIC;
import static org.objectweb.asm.Opcodes.INVOKEVIRTUAL;
import static org.objectweb.asm.Opcodes.LLOAD;
import static org.objectweb.asm.Opcodes.NEW;
import static org.objectweb.asm.Opcodes.PUTFIELD;
import static org.objectweb.asm.Opcodes.RETURN;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import metweaks.ASMConfig;
import metweaks.MeTweaksConfig;
import metweaks.network.SyncedConfig;

public class TCallsConquest {
	static void transformLOTRBiomeSpawnList$FactionContainer(ClassNode clazz) {
    	for(MethodNode method : clazz.methods) {
    		if(method.name.equals("getEffectiveConquestStrength") && method.desc.equals("(Lnet/minecraft/world/World;Llotr/common/world/map/LOTRConquestZone;)F")) {

        		boolean found = false;
        		LabelNode label = new LabelNode();
        		
				for(AbstractInsnNode node : method.instructions.toArray()) {
					
					if(node.getOpcode() == FSTORE && ((VarInsnNode) node).var == 3 && !found) {
						InsnList toInsert = new InsnList();
						toInsert.add(new FieldInsnNode(GETSTATIC, Type.getInternalName(MeTweaksConfig.class), "allyConquestSpawns", "Z"));	
						toInsert.add(new JumpInsnNode(IFEQ, label));
						method.instructions.insert(node, toInsert);
						found = true;
					}
					
					if(found && node.getOpcode() == FRETURN) {
						method.instructions.insertBefore(node.getPrevious(), label);
						log.info(coreprefix+ ": Patched LOTRBiomeSpawnList$FactionContainer.getEffectiveConquestStrength()");
						return;
					}
				}

            }
        }
    }
	
	static void transformLOTRLevelData(ClassNode clazz) {
    	for(MethodNode method : clazz.methods) {
    		if(method.desc.equals("()V") && (method.name.equals("save") || method.name.equals("load"))) {
    			boolean done = false;
    			boolean save = method.name.equals("save");
    			int counter = 0;
    			int localLevelData = save ? 1 : 0;
    			for(AbstractInsnNode node : method.instructions.toArray()) {
    				if(node.getOpcode() == ALOAD && ((VarInsnNode) node).var == localLevelData && !done) { // levelData
    					counter++;
    					
    					if(counter < 5 && !save) {
							continue;
						}
    					
    					InsnList toInsert = new InsnList();
    					
    					toInsert.add(new VarInsnNode(ALOAD, localLevelData));
    					toInsert.add(new MethodInsnNode(INVOKESTATIC, Type.getInternalName(Hooks.class), 
    							save ? "saveLvLData" : "loadLvLData", 
    							"(Lnet/minecraft/nbt/NBTTagCompound;)V", false));
						done = true;
						method.instructions.insertBefore(node, toInsert);
    					log.info(coreprefix+": Patched LOTRLevelData."+method.name+"()");
    					break;
    				}
    			}
    		}
    	}
    	
    }
    
    static void transformLOTRConquestZone(ClassNode clazz) {
    	for(MethodNode method : clazz.methods) {
    		if(method.name.equals("calcTimeStrReduction") && method.desc.equals("(J)F")) {
    			method.instructions.clear();
    			InsnList toInsert = new InsnList();
    			toInsert.add(new VarInsnNode(LLOAD, 1)); // worldTime
    			toInsert.add(new VarInsnNode(ALOAD, 0)); // zone
    			toInsert.add(new FieldInsnNode(GETFIELD, "lotr/common/world/map/LOTRConquestZone", "lastChangeTime", "J"));
    			toInsert.add(new FieldInsnNode(INVOKESTATIC, Type.getInternalName(Hooks.class), "getReductionTime", "(JJ)F"));
    			toInsert.add(new InsnNode(FRETURN));
    			method.instructions.insert(toInsert);
    			log.info(coreprefix+": Patched LOTRConquestZone.calcTimeStrReduction()");
    			return;
    		}
    	}
    }
    
    static void transformLOTRConquestGrid(ClassNode clazz) {
        for (MethodNode method : clazz.methods) {

            // ---------- allyConquestSpawns: getConquestEffectIn ----------
            if (ASMConfig.allyConquestSpawns) {
                if (method.name.equals("getConquestEffectIn") && method.desc.equals(
                        "(Lnet/minecraft/world/World;Llotr/common/world/map/LOTRConquestZone;"
                        + "Llotr/common/fac/LOTRFaction;)"
                        + "Llotr/common/world/map/LOTRConquestGrid$ConquestEffective;")) {

                    boolean patched = false;
                    for (AbstractInsnNode node : method.instructions.toArray()) {
                        if (node.getOpcode() == GETSTATIC
                                && node.getNext() != null
                                && node.getNext().getOpcode() == ARETURN
                                && ((FieldInsnNode) node).name.equals("EFFECTIVE")) {

                            InsnList toInsert = new InsnList();
                            toInsert.add(new FieldInsnNode(GETSTATIC,
                                    Type.getInternalName(MeTweaksConfig.class),
                                    "allyConquestSpawns", "Z"));
                            LabelNode skipLabel = new LabelNode();
                            toInsert.add(new JumpInsnNode(IFNE, skipLabel));
                            toInsert.add(new FieldInsnNode(GETSTATIC,
                                    "lotr/common/world/map/LOTRConquestGrid$ConquestEffective",
                                    "NO_EFFECT",
                                    "Llotr/common/world/map/LOTRConquestGrid$ConquestEffective;"));
                            toInsert.add(new InsnNode(ARETURN));

                            toInsert.add(skipLabel);
                            toInsert.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));

                            AbstractInsnNode target = node.getNext().getNext(); // после areturn
                            while (target != null && target.getOpcode() == -1) {
                                target = target.getNext();
                            }
                            if (target == null) {
                                log.error(coreprefix
                                        + ": getConquestEffectIn() no instruction after EFFECTIVE return");
                                break;
                            }
                            method.instructions.insertBefore(target, toInsert);

                            log.info(coreprefix + ": Patched LOTRConquestGrid.getConquestEffectIn()");
                            patched = true;
                            break;
                        }
                    }
                    if (!patched) {
                        log.error(coreprefix + ": getConquestEffectIn() EFFECTIVE return not found");
                    }
                }
            }

            // ---------- allyKillReduceConquest: doRadialConquest ----------
            if (ASMConfig.allyKillReduceConquest) {
                if (method.name.equals("doRadialConquest") && method.desc.equals(
                        "(Lnet/minecraft/world/World;Llotr/common/world/map/LOTRConquestZone;"
                        + "Lnet/minecraft/entity/player/EntityPlayer;"
                        + "Llotr/common/fac/LOTRFaction;Llotr/common/fac/LOTRFaction;FF)F")) {
                }
            }
        }
    }
    
    static void transformLOTRReflection(ClassNode clazz) {
    	for(MethodNode method : clazz.methods) {
        	if(method.name.equals("getHorseInv") && method.desc.equals("(Lnet/minecraft/entity/passive/EntityHorse;)Lnet/minecraft/inventory/AnimalChest;")) {
        		method.instructions.clear();
        		method.tryCatchBlocks.clear();
        		
        		InsnList toInsert = new InsnList();
        		toInsert.add(new VarInsnNode(ALOAD, 0)); // horse
        		
        		toInsert.add(new MethodInsnNode(INVOKESTATIC, 
        				Type.getInternalName(HooksLOTR.class), 
    					"getHorseInv", 
    					"(Lnet/minecraft/entity/passive/EntityHorse;)Lnet/minecraft/inventory/AnimalChest;", false));
        		toInsert.add(new InsnNode(ARETURN));
        		
        		method.instructions.insert(toInsert);
        		log.info(coreprefix+ ": Replaced LOTRReflection.getHorseInv()");
        		return;
           }
        }
    }
    
    static void transformFMLHandshakeMessage$ModIdData(ClassNode classNode) {
		classNode.fields.add(new FieldNode(ACC_PUBLIC, "syncedconfig", Type.getDescriptor(SyncedConfig.class), null, null));
    	log.info(coreprefix+": Added Field syncedconfig to FMLHandshakeMessage$ModIdData");
    	
    	for(MethodNode method : classNode.methods) {
    		if(method.desc.equals("(Lio/netty/buffer/ByteBuf;)V")) {
    			boolean toBytes = method.name.equals("toBytes");
    			if(toBytes || method.name.equals("fromBytes")) {
    				InsnList list = new InsnList();
        			list.add(new VarInsnNode(ALOAD, 0)); // modIds
        			list.add(new TypeInsnNode(NEW, Type.getInternalName(SyncedConfig.class)));
        			list.add(new InsnNode(DUP));
        			list.add(new MethodInsnNode(INVOKESPECIAL, Type.getInternalName(SyncedConfig.class), "<init>", "()V", false));
        			
        			list.add(new FieldInsnNode(PUTFIELD, "cpw/mods/fml/common/network/handshake/FMLHandshakeMessage$ModIdData", "syncedconfig", Type.getDescriptor(SyncedConfig.class)));
        			
        			list.add(new VarInsnNode(ALOAD, 0)); // modIds
        			list.add(new FieldInsnNode(GETFIELD, "cpw/mods/fml/common/network/handshake/FMLHandshakeMessage$ModIdData", "syncedconfig", Type.getDescriptor(SyncedConfig.class)));
        			list.add(new VarInsnNode(ALOAD, 1)); // buffer
        			list.add(new MethodInsnNode(INVOKEVIRTUAL, Type.getInternalName(SyncedConfig.class), method.name, "(Lio/netty/buffer/ByteBuf;)V", false));
        			
        			method.instructions.insertBefore(lastBackwards(method.instructions.getLast(), RETURN), list);
        			log.info(coreprefix+": Patched FMLHandshakeMessage$ModIdData."+method.name+"()");
    			}
    		}
    	}
    }
    
    static void transformFMLHandshakeClientState$WAITINGSERVERCOMPLETE(ClassNode classNode) {
    	for(MethodNode method : classNode.methods) {
    		if(method.name.equals("accept") && method.desc.equals("(Lio/netty/channel/ChannelHandlerContext;Lcpw/mods/fml/common/network/handshake/FMLHandshakeMessage;)Lcpw/mods/fml/common/network/handshake/FMLHandshakeClientState;")) {
     			for(AbstractInsnNode node : method.instructions.toArray()) {
     				//if(modIds.syncedconfig.checkRestriction(ctx))
     	            //	return ERROR;

     				if(node.getOpcode() == ASTORE && ((VarInsnNode) node).var == 3) { // modIds
     					InsnList list = new InsnList();
     					list.add(new VarInsnNode(ALOAD, 3)); // modIds
     					
     					list.add(new FieldInsnNode(GETFIELD, "cpw/mods/fml/common/network/handshake/FMLHandshakeMessage$ModIdData", "syncedconfig", Type.getDescriptor(SyncedConfig.class)));
     					list.add(new VarInsnNode(ALOAD, 1)); // ctx
     					list.add(new MethodInsnNode(INVOKEVIRTUAL, Type.getInternalName(SyncedConfig.class), "checkRestriction", "(Lio/netty/channel/ChannelHandlerContext;)Z", false));
     					LabelNode label = new LabelNode();
     	     			list.add(new JumpInsnNode(IFEQ, label));
     	     			list.add(new FieldInsnNode(GETSTATIC, "cpw/mods/fml/common/network/handshake/FMLHandshakeClientState$4", "ERROR", "Lcpw/mods/fml/common/network/handshake/FMLHandshakeClientState;"));
     	     			list.add(new InsnNode(ARETURN));
     	     			list.add(label);
     					method.instructions.insert(node, list);
     					log.info(coreprefix+": Patched FMLHandshakeClientState$WAITINGSERVERCOMPLETE.accept()");
     					return;
     				}
     			}
     		}
    	}
    }
    
    static void transformLOTRPlayerData(ClassNode classNode) {
    	
    	
    	for(MethodNode method : classNode.methods) {
    		if(ASMConfig.hiredsConquerForTheirFaction && method.name.equals("addAlignment") && method.desc.equals("(Lnet/minecraft/entity/player/EntityPlayer;Llotr/common/fac/LOTRAlignmentValues$AlignmentBonus;Llotr/common/fac/LOTRFaction;Ljava/util/List;DDD)Llotr/common/fac/LOTRAlignmentBonusMap;")) {
    			int varConquerFaction = method.maxLocals;
    			boolean addedVar = false;
    			
    			for(AbstractInsnNode node : method.instructions.toArray()) {
     				if(!addedVar && node.getOpcode() == ASTORE && ((VarInsnNode) node).var == 16) { // List<LOTRFaction> killBonuses
     					method.maxLocals++;
     					InsnList list = new InsnList();
     					list.add(new VarInsnNode(ALOAD, 0)); // playerdata (this)
     					list.add(new VarInsnNode(ALOAD, 2)); // source
     					list.add(new MethodInsnNode(INVOKESTATIC, Type.getInternalName(HooksLOTR.class), "getConquerFaction", "(Llotr/common/LOTRPlayerData;Llotr/common/fac/LOTRAlignmentValues$AlignmentBonus;)Llotr/common/fac/LOTRFaction;", false));
     					list.add(new VarInsnNode(ASTORE, varConquerFaction));
     					method.instructions.insert(list);
     					addedVar = true;
     				}
     				else if(addedVar && node.getOpcode() == INVOKEVIRTUAL && ((MethodInsnNode) node).name.equals("getPledgeFaction")) {
     					method.instructions.remove(node.getPrevious()); // remove "this" from stack
     					method.instructions.set(node, new VarInsnNode(ALOAD, varConquerFaction));
     					log.info(coreprefix+": Patched LOTRPlayerData.addAlignment()");
     					break;
     				}
     			}
     		}
    		else if(ASMConfig.moreEvents && method.name.equals("fastTravelTo") && method.desc.equals("(Llotr/common/world/map/LOTRAbstractWaypoint;)V")) {
    			LabelNode skipLabel = null;
    			
    			for(AbstractInsnNode node : method.instructions.toArray()) {
    				if(node.getOpcode() == ASTORE && ((VarInsnNode) node).var == 11) { // init of Set<EntityLiving> removes
    					AbstractInsnNode newInsn = node.getPrevious().getPrevious().getPrevious();
    					if(newInsn.getOpcode() == NEW) { // expecting no other nodes in between
    						InsnList list = new InsnList();
    						LabelNode label = new LabelNode();
         					list.add(new VarInsnNode(ALOAD, 2)); // player
         					list.add(new VarInsnNode(ALOAD, 1)); // waypoint
         					list.add(new VarInsnNode(ALOAD, 10)); // toTransport
         					list.add(new VarInsnNode(ALOAD, 9)); // entities
         					list.add(new MethodInsnNode(INVOKESTATIC, Type.getInternalName(HooksLOTR.class), "onFastTravelTransport", 
         						"(Lnet/minecraft/entity/player/EntityPlayer;Llotr/common/world/map/LOTRAbstractWaypoint;Ljava/util/Set;Ljava/util/List;)Z", false));
         					list.add(new JumpInsnNode(IFEQ, label));
         					list.add(new InsnNode(RETURN)); // event canceled
         					list.add(label);
         					method.instructions.insertBefore(newInsn, list);
         					//break;
    					}
    				}
    				else if(node.getOpcode() == INSTANCEOF && ((TypeInsnNode) node).desc.equals("lotr/common/world/map/LOTRCustomWaypoint")) { // replace label that directs to end with out label
    					AbstractInsnNode jumpInsn = node.getNext();
    					if(jumpInsn.getOpcode() == IFEQ) { // expecting no other nodes in between
    						skipLabel = new LabelNode();
    						method.instructions.set(jumpInsn, new JumpInsnNode(IFEQ, skipLabel));
    					}
    				}
    				else if(skipLabel != null && node.getOpcode() == INVOKESTATIC && ((MethodInsnNode) node).name.equals("logTravel")) { // add the new label here and add the event after
    					InsnList list = new InsnList();
    					list.add(skipLabel);
    					list.add(new VarInsnNode(ALOAD, 2)); // player
    					list.add(new VarInsnNode(ALOAD, 1)); // waypoint
    					list.add(new VarInsnNode(ILOAD, 12)); // i / x
    					list.add(new VarInsnNode(ILOAD, 14)); // j / y
    					list.add(new VarInsnNode(ILOAD, 13)); // k / z
    					list.add(new MethodInsnNode(INVOKESTATIC, Type.getInternalName(HooksLOTR.class), "onFastTravelSuccess", 
    						"(Lnet/minecraft/entity/player/EntityPlayer;Llotr/common/world/map/LOTRAbstractWaypoint;III)V", false));
    					method.instructions.insert(node, list);
    					log.info(coreprefix+": Patched LOTRPlayerData.fastTravelTo()");
    					break;
    				}
    			}
    		}
    	}
    }
}
