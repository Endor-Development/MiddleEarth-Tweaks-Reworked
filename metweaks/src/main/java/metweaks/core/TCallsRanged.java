package metweaks.core;

import static metweaks.core.ClassHandler.lastBackwards;
import static metweaks.core.ClassTransformer.coreprefix;
import static metweaks.core.ClassTransformer.log;
import static metweaks.core.ClassTransformer.obf;
import static org.objectweb.asm.Opcodes.ALOAD;
import static org.objectweb.asm.Opcodes.BASTORE;
import static org.objectweb.asm.Opcodes.DUP;
import static org.objectweb.asm.Opcodes.FCMPG;
import static org.objectweb.asm.Opcodes.FLOAD;
import static org.objectweb.asm.Opcodes.GETFIELD;
import static org.objectweb.asm.Opcodes.GETSTATIC;
import static org.objectweb.asm.Opcodes.GOTO;
import static org.objectweb.asm.Opcodes.ICONST_1;
import static org.objectweb.asm.Opcodes.IFGE;
import static org.objectweb.asm.Opcodes.ILOAD;
import static org.objectweb.asm.Opcodes.INVOKESTATIC;
import static org.objectweb.asm.Opcodes.INVOKEVIRTUAL;
import static org.objectweb.asm.Opcodes.ISTORE;
import static org.objectweb.asm.Opcodes.RETURN;

import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import metweaks.ASMConfig;
import metweaks.guards.customranged.CustomRanged;

public class TCallsRanged {
	static void transformLOTREntityTauredainBlowgunner(ClassNode classNode) {
    	// disable patch if we use the new ranged bridge
    	
    	String name = obf ? "func_82196_d" : "attackEntityWithRangedAttack";
    	for(MethodNode method : classNode.methods) {
    		if(method.name.equals(name) && method.desc.equals("(Lnet/minecraft/entity/EntityLivingBase;F)V")) {
	    		for(AbstractInsnNode node : method.instructions.toArray()) {
	    			if(node.getOpcode() == DUP) {
	    				LabelNode labelskippoison = new LabelNode();
	        			LabelNode labelskip = new LabelNode();
	        			
	        			InsnList list = new InsnList();
	        			list.add(new VarInsnNode(ALOAD, 0)); // this
	        			list.add(new FieldInsnNode(GETFIELD, "lotr/common/entity/npc/LOTREntityTauredainBlowgunner", obf ? "field_70146_Z" : "rand", "Ljava/util/Random;"));
	        			list.add(new MethodInsnNode(INVOKEVIRTUAL, "java/util/Random", "nextFloat", "()F", false));
	        			list.add(new LdcInsnNode(ASMConfig.tauredainPoisonDartChance / 100.0F)); // chance
	        			list.add(new InsnNode(FCMPG));
	        			list.add(new JumpInsnNode(IFGE, labelskippoison));
	        			list.add(new FieldInsnNode(GETSTATIC, "lotr/common/content/LOTRItems", "tauredainDartPoisoned", "Lnet/minecraft/item/Item;"));
	        			list.add(new JumpInsnNode(GOTO, labelskip));
	        			list.add(labelskippoison);
	        			
	        			method.instructions.insert(node.getNext(), labelskip);
	        			method.instructions.insertBefore(node.getNext(), list);
	        			log.info(coreprefix+": Patched LOTREntityTauredainBlowgunner.attackEntityWithRangedAttack()");
	        			return;
	    			}
	    		}
    		}
    	}
	}
	
	static void transformLOTREntityAIRangedAttack(ClassNode classNode) {
	    final String descLaunch = "(Lnet/minecraft/entity/IRangedAttackMob;"
	                            + "Lnet/minecraft/entity/EntityLivingBase;F)V";
	    final String descInit   = "(Lnet/minecraft/entity/IRangedAttackMob;)V";

	    for (MethodNode method : classNode.methods) {

	        if (method.name.equals("launchProjectile") && method.desc.equals(descLaunch)) {
	            method.instructions.clear();
	            if (method.localVariables != null) {
					method.localVariables.clear();
				}
	            if (method.tryCatchBlocks != null) {
					method.tryCatchBlocks.clear();
				}

	            InsnList insns = new InsnList();
	            insns.add(new VarInsnNode(ALOAD, 1)); 
	            insns.add(new VarInsnNode(ALOAD, 2)); 
	            insns.add(new VarInsnNode(FLOAD, 3)); 
	            insns.add(new MethodInsnNode(
	                    INVOKESTATIC,
	                    Type.getInternalName(CustomRanged.class),
	                    "launchProjectile",
	                    descLaunch,
	                    false));
	            insns.add(new InsnNode(RETURN));

	            method.instructions.insert(insns);
	            log.info(coreprefix + ": Patched LOTREntityAIRangedAttack.launchProjectile()");
	        }

	        else if (method.name.equals("initRanged") && method.desc.equals(descInit)) {
	            method.instructions.clear();
	            if (method.localVariables != null) {
					method.localVariables.clear();
				}
	            if (method.tryCatchBlocks != null) {
					method.tryCatchBlocks.clear();
				}

	            InsnList insns = new InsnList();
	            if (ASMConfig.guardsEquipRanged) {           
	                insns.add(new VarInsnNode(ALOAD, 1));    
	                insns.add(new MethodInsnNode(
	                        INVOKESTATIC,
	                        Type.getInternalName(CustomRanged.class),
	                        "initRanged",
	                        descInit,
	                        false));
	            }
	            insns.add(new InsnNode(RETURN));

	            method.instructions.insert(insns);
	            log.info(coreprefix + ": Patched LOTREntityAIRangedAttack.initRanged()");
	        }
	    }
	}
	
	static void transformLOTRContainerHiredWarriorInventory(ClassNode classNode) {
    	for(MethodNode method : classNode.methods) {
    		if(method.name.equals("<init>") && method.desc.equals("(Lnet/minecraft/entity/player/InventoryPlayer;Llotr/common/entity/npc/LOTREntityNPC;)V")) {
    			String searchCall = "isOrcBombardier";
    			boolean foundPart1 = false;
    			for(AbstractInsnNode node : method.instructions.toArray()) {
    				
    				if(node.getOpcode() == INVOKEVIRTUAL && ((MethodInsnNode) node).name.equals(searchCall)) {
    					if(foundPart1) {
    						InsnList list = new InsnList();
    					    list.add(new VarInsnNode(ALOAD, 0)); // this
    						list.add(new VarInsnNode(ALOAD, 0)); // this
    						list.add(new FieldInsnNode(GETFIELD, "lotr/common/inventory/LOTRContainerHiredWarriorInventory", "theNPC", "Llotr/common/entity/npc/LOTREntityNPC;"));
    						list.add(new MethodInsnNode(INVOKESTATIC, Type.getInternalName(CustomRanged.class), "setupContainer", "(Llotr/common/inventory/LOTRContainerHiredWarriorInventory;Llotr/common/entity/npc/LOTREntityNPC;)V", false));
    					    method.instructions.insert(node.getNext().getNext(), list);
    					    log.info(coreprefix+": Patched LOTRContainerHiredWarriorInventory.<init>()");
    						return;
    					}
    					searchCall = obf ? "func_75146_a" : "addSlotToContainer";
    					foundPart1 = true;
    				}
    			}
    		}
    	}
    }
	
	static void transformLOTRGuiHiredWarriorInventory(ClassNode classNode) {
    	String name = obf ? "func_146976_a" : "drawGuiContainerBackgroundLayer";
    	for(MethodNode method : classNode.methods) {
    		
    		if(method.name.equals(name) && method.desc.equals("(FII)V")) {
    			//CustomRanged.drawGuiContainerBackgroundLayer(containerInv, this, guiLeft, guiTop);
    			InsnList list = new InsnList();
				list.add(new VarInsnNode(ALOAD, 0)); // this
				list.add(new FieldInsnNode(GETFIELD, "lotr/client/gui/LOTRGuiHiredWarriorInventory", "containerInv", "Llotr/common/inventory/LOTRContainerHiredWarriorInventory;"));
				list.add(new VarInsnNode(ALOAD, 0)); // this (instance)
				list.add(new VarInsnNode(ALOAD, 0)); // this
				list.add(new FieldInsnNode(GETFIELD, "lotr/client/gui/LOTRGuiHiredWarriorInventory", obf ? "field_147003_i" : "guiLeft", "I"));
				list.add(new VarInsnNode(ALOAD, 0)); // this
				list.add(new FieldInsnNode(GETFIELD, "lotr/client/gui/LOTRGuiHiredWarriorInventory", obf ? "field_147009_r" : "guiTop", "I"));
				list.add(new MethodInsnNode(INVOKESTATIC, Type.getInternalName(CustomRanged.class), "drawGuiContainerBackgroundLayer", "(Llotr/common/inventory/LOTRContainerHiredWarriorInventory;Llotr/client/gui/LOTRGuiHiredWarriorInventory;II)V", false));

				method.instructions.insertBefore(lastBackwards(method.instructions.getLast(), RETURN), list);
				log.info(coreprefix+": Patched LOTRGuiHiredWarriorInventory.drawGuiContainerBackgroundLayer()");
				return;
    		}
    	}
    }
    
    static void transformLOTRInventoryHiredReplacedItems(ClassNode classNode) {
    	for(MethodNode method : classNode.methods) {
    		if(method.name.equals("setReplacedEquipment") && method.desc.equals("(ILnet/minecraft/item/ItemStack;Z)V")) {
    			for(AbstractInsnNode node : method.instructions.toArray()) {
    				if(node.getOpcode() == BASTORE) {
    					// flag = true to avoid execution of following codeblock
    					InsnList list = new InsnList();
    					list.add(new InsnNode(ICONST_1));
    					list.add(new VarInsnNode(ISTORE, 3)); // flag
    					method.instructions.insert(node, list);
    					log.info(coreprefix+": Patched LOTRInventoryHiredReplacedItems.setReplacedEquipment()");
    					break;
    				}
    				
    			}
    		}
    		else if(method.name.equals("equipReplacement") && method.desc.equals("(ILnet/minecraft/item/ItemStack;)V")) {
    			method.instructions.clear();
    			method.localVariables.clear();
    			// CustomRanged.equipReplacement(this, i, itemstack, replacedMeleeWeapons, theNPC, getReplacedEquipment(i));
    			InsnList list = new InsnList();
    			list.add(new VarInsnNode(ALOAD, 0)); // this
    			list.add(new VarInsnNode(ILOAD, 1)); // i (slot number)
    			list.add(new VarInsnNode(ALOAD, 2)); // itemstack
    			list.add(new VarInsnNode(ALOAD, 0)); // this
    			list.add(new FieldInsnNode(GETFIELD, "lotr/common/entity/npc/LOTRInventoryHiredReplacedItems", "replacedMeleeWeapons", "Z"));
    			list.add(new VarInsnNode(ALOAD, 0)); // this
    			list.add(new FieldInsnNode(GETFIELD, "lotr/common/entity/npc/LOTRInventoryHiredReplacedItems", "theNPC", "Llotr/common/entity/npc/LOTREntityNPC;"));
    			list.add(new VarInsnNode(ALOAD, 0)); // this
    			list.add(new VarInsnNode(ILOAD, 1)); // i (slot number)
    			list.add(new MethodInsnNode(INVOKEVIRTUAL, "lotr/common/entity/npc/LOTRInventoryHiredReplacedItems", "getReplacedEquipment", "(I)Lnet/minecraft/item/ItemStack;", false));
			    
    			list.add(new MethodInsnNode(INVOKESTATIC, Type.getInternalName(CustomRanged.class), "equipReplacement", "(Llotr/common/entity/npc/LOTRInventoryHiredReplacedItems;ILnet/minecraft/item/ItemStack;ZLlotr/common/entity/npc/LOTREntityNPC;Lnet/minecraft/item/ItemStack;)V", false));
    			list.add(new InsnNode(RETURN)); // this
    			method.instructions.insert(list);
    			log.info(coreprefix+": Patched LOTRInventoryHiredReplacedItems.equipReplacement()");
    			return; // prev method should have passed already, we can leave
    		}
    	}
    }
}
