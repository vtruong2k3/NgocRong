package services;
import consts.ConstPlayer;
import item.Item;
import player.NewPet;
import player.Pet;
import player.Player;
import map.Service.ChangeMapService;
import player.Service.InventoryService;
import java.util.ArrayList;
import java.util.List;
import skill.Skill;
import utils.SkillUtil;
import utils.Util;

public class PetService {

    public static final short MABU_EGG_ITEM_ID = 568;

    private static final String[] PET_TYPE_LABELS = {
        "Đệ tử thường",
        "Mabư",
        "Beerus",
        "Black Goku",
        "Black Goku Rose",
        Pet.VIP_NAME
    };

    private static PetService instance;

    public static PetService gI() {
        if (instance == null) {
            instance = new PetService();
        }
        return instance;
    }

    public void createNormalPet(Player player, int gender, byte... limitPower) {
        new Thread(() -> {
            try {
                createNewPet(player, false, false, false, false, (byte) gender);
                if (limitPower != null && limitPower.length == 1) {
                    player.pet.nPoint.limitPower = limitPower[0];
                }
                Thread.sleep(1000);
                Service.gI().chatJustForMe(player, player.pet, "Xin hãy thu nhận làm đệ tử");
            } catch (Exception e) {
            }
        }).start();
    }

    public void createNormalPet(Player player, byte... limitPower) {
        new Thread(() -> {
            try {
                createNewPet(player, false, false, false, false);
                if (limitPower != null && limitPower.length == 1) {
                    player.pet.nPoint.limitPower = limitPower[0];
                }
                Thread.sleep(1000);
                Service.gI().chatJustForMe(player, player.pet, "Xin hãy thu nhận làm đệ tử");
            } catch (Exception e) {
            }
        }).start();
    }

   public void createBlack(Player player, int gender, byte... limitPower) {
        new Thread(() -> {
            try {
                createNewPet(player, false, false,true,false, (byte) gender);
                if (limitPower != null && limitPower.length == 1) {
                    player.pet.nPoint.limitPower = limitPower[0];
                }
                Thread.sleep(1000);
                Service.gI().chatJustForMe(player, player.pet, "Oa oa oa...");
            } catch (Exception e) {
            }
        }).start();
    }
    public void createBlackGokuRose(Player player, int gender, byte... limitPower) {
        new Thread(() -> {
            try {
                createNewPet(player, false, false, false, true, (byte) gender);
                if (limitPower != null && limitPower.length == 1) {
                    player.pet.nPoint.limitPower = limitPower[0];
                }
                Thread.sleep(1000);
                Service.gI().chatJustForMe(player, player.pet, "oa oa oa...");
            } catch (Exception e) {
            }
        }).start();
    }


    public static String getPetTypeDisplayName(int typePet) {
        if (typePet < 0 || typePet >= PET_TYPE_LABELS.length) {
            return "Không rõ (" + typePet + ")";
        }
        return PET_TYPE_LABELS[typePet];
    }

    /**
     * Replaces any existing pet cleanly and immediately spawns the chosen pet type (0..5) for an admin.
     */
    public boolean grantPetForAdmin(Player player, byte typePet) {
        if (player == null || !player.isAdmin()) {
            return false;
        }
        return createOrReplacePet(player, typePet, player.gender);
    }

    /**
     * Grants or replaces the chosen pet type (0..5) on a target player when requested by a valid admin.
     */
    public boolean grantPetToTargetForAdmin(Player admin, Player target, byte typePet) {
        if (admin == null || !admin.isAdmin()) {
            return false;
        }
        if (target == null || target.beforeDispose || target.nPoint == null) {
            if (admin.getSession() != null) {
                Service.gI().sendThongBao(admin, "Người chơi đã offline hoặc không hợp lệ");
            }
            return false;
        }
        boolean ok = createOrReplacePet(target, typePet, target.gender);
        if (ok && !target.equals(admin) && admin.getSession() != null) {
            Service.gI().sendThongBao(admin,
                    "Đã cấp đệ tử " + getPetTypeDisplayName(typePet) + " cho " + target.name);
        }
        return ok;
    }

    /**
     * Grants 1 Mabu Egg (568) into the target player's bag when requested by a valid admin.
     */
    public boolean grantMabuEggToTargetForAdmin(Player admin, Player target) {
        if (admin == null || !admin.isAdmin()) {
            return false;
        }
        if (target == null || target.beforeDispose || target.inventory == null) {
            if (admin.getSession() != null) {
                Service.gI().sendThongBao(admin, "Người chơi đã offline hoặc không hợp lệ");
            }
            return false;
        }
        Item egg = ItemService.gI().createNewItem(MABU_EGG_ITEM_ID, 1);
        if (egg == null || egg.template == null) {
            if (admin.getSession() != null) {
                Service.gI().sendThongBao(admin, "Không tìm thấy mẫu vật phẩm Trứng Mabư");
            }
            return false;
        }
        boolean added;
        synchronized (target.inventory) {
            added = InventoryService.gI().addItemBag(target, egg);
        }
        if (!added) {
            if (admin.getSession() != null) {
                Service.gI().sendThongBao(admin, "Hành trang của " + target.name + " đã đầy");
            }
            return false;
        }
        InventoryService.gI().sendItemBags(target);
        if (target.getSession() != null) {
            Service.gI().sendThongBao(target, "Bạn vừa nhận được Quả Trứng Mabư, hãy sử dụng rồi về nhà ấp nở");
        }
        if (!target.equals(admin) && admin.getSession() != null) {
            Service.gI().sendThongBao(admin, "Đã phát Quả Trứng Mabư cho " + target.name);
        }
        return true;
    }

    /**
     * Synchronously cleans up any active/fused pet, creates the requested pet type (0..4), and joins the master's zone.
     */
    public boolean createOrReplacePet(Player player, byte typePet, int gender) {
        if (player == null || typePet < 0 || typePet >= PET_TYPE_LABELS.length) {
            return false;
        }
        List<Skill> vipSkills = typePet == Pet.TYPE_VIP ? createVipPetSkills() : null;
        if (typePet == Pet.TYPE_VIP && vipSkills == null) {
            return false;
        }
        byte normalizedGender = (byte) (gender >= 0 && gender <= 2
                ? gender
                : (player.gender >= 0 && player.gender <= 2 ? player.gender : 0));

        synchronized (player) {
            if (player.pet != null) {
                if (player.fusion != null && player.fusion.typeFusion != ConstPlayer.NON_FUSION) {
                    if (player.zone != null) {
                        player.pet.unFusion();
                    } else {
                        player.fusion.typeFusion = ConstPlayer.NON_FUSION;
                    }
                }
                player.pet.beforeDispose = true;
                player.pet.dispose();
                player.pet = null;
            }
            createNewPet(player, typePet == 1, typePet == 2, typePet == 3,
                    typePet == 4 || typePet == Pet.TYPE_VIP, normalizedGender);
            if (typePet == Pet.TYPE_VIP && !configureVipPet(player.pet, vipSkills)) {
                return false;
            }
            if (player.zone != null && player.pet != null) {
                player.pet.joinMapMaster();
            }
        }

        if (player.getSession() != null) {
            Service.gI().sendThongBao(player, "Đã nhận đệ tử " + PET_TYPE_LABELS[typePet]);
            if (player.pet != null && player.zone != null && player.zone.equals(player.pet.zone)) {
                Service.gI().chatJustForMe(player, player.pet,
                        typePet == 0 ? "Xin hãy thu nhận làm đệ tử"
                                : typePet == Pet.TYPE_VIP ? "Sức mạnh Vô Cực đã thức tỉnh!" : "Oa oa oa...");
            }
        }
        return true;
    }

    public static List<Skill> createVipPetSkills() {
        byte[] skillIds = {
            Skill.DRAGON,
            Skill.KAMEJOKO,
            Skill.THAI_DUONG_HA_SAN,
            Skill.BIEN_KHI,
            Skill.KHIEN_NANG_LUONG
        };
        List<Skill> skills = new ArrayList<>(7);
        for (byte skillId : skillIds) {
            Skill skill = SkillUtil.createSkill(skillId, 1);
            if (skill == null) {
                skills.forEach(Skill::dispose);
                return null;
            }
            if (skillId == Skill.KAMEJOKO) {
                skill.coolDown = 1000;
            }
            skills.add(skill);
        }
        skills.add(SkillUtil.createSkillLevel0(-1));
        skills.add(SkillUtil.createSkillLevel0(-1));
        return skills;
    }

    public static boolean configureVipPet(Pet pet, List<Skill> skills) {
        if (pet == null || pet.master == null || pet.playerSkill == null || pet.nPoint == null
                || skills == null || skills.size() < 7) {
            return false;
        }
        byte[] expectedSkillIds = {
            Skill.DRAGON,
            Skill.KAMEJOKO,
            Skill.THAI_DUONG_HA_SAN,
            Skill.BIEN_KHI,
            Skill.KHIEN_NANG_LUONG
        };
        for (int i = 0; i < expectedSkillIds.length; i++) {
            Skill skill = skills.get(i);
            if (skill == null || skill.template == null || skill.template.id != expectedSkillIds[i]) {
                return false;
            }
        }

        if (pet.playerSkill.skills != null) {
            pet.playerSkill.skills.forEach(skill -> {
                if (skill != null) {
                    skill.dispose();
                }
            });
        }
        pet.playerSkill.skills = new ArrayList<>(skills);
        pet.playerSkill.skillSelect = pet.playerSkill.skills.get(0);
        pet.typePet = Pet.TYPE_VIP;
        pet.name = "$" + Pet.VIP_NAME;
        pet.isTransform = false;
        pet.nPoint.calPoint();
        pet.nPoint.setFullHpMp();
        return true;
    }

    public void createBeerusPet(Player player, int gender, byte... limitPower) {
        new Thread(() -> {
            try {
                createNewPet(player, false, true, false, false, (byte) gender);
                if (limitPower != null && limitPower.length == 1) {
                    player.pet.nPoint.limitPower = limitPower[0];
                }
                Thread.sleep(1000);
                Service.gI().chatJustForMe(player, player.pet, "Oa oa oa...");
            } catch (Exception e) {
            }
        }).start();
    }

    public void createMabuPet(Player player, int gender, byte... limitPower) {
        new Thread(() -> {
            try {
                createNewPet(player, true, false, false, false, (byte) gender);
                if (limitPower != null && limitPower.length == 1) {
                    player.pet.nPoint.limitPower = limitPower[0];
                }
                Thread.sleep(1000);
                Service.gI().chatJustForMe(player, player.pet, "Oa oa oa...");
            } catch (Exception e) {
            }
        }).start();
    }

    public void changeNormalPet(Player player, int gender) {
        byte limitPower = player.pet.nPoint.limitPower;
        if (player.fusion.typeFusion != ConstPlayer.NON_FUSION) {
            player.pet.unFusion();
        }
        ChangeMapService.gI().exitMap(player.pet);
        player.pet.dispose();
        player.pet = null;
        createNormalPet(player, gender, limitPower);
    }

    public void changeNormalPet(Player player) {
        byte limitPower = player.pet.nPoint.limitPower;
        if (player.fusion.typeFusion != ConstPlayer.NON_FUSION) {
            player.pet.unFusion();
        }
        ChangeMapService.gI().exitMap(player.pet);
        player.pet.dispose();
        player.pet = null;
        createNormalPet(player, limitPower);
    }

    public void changeMabuPet(Player player) {
        byte limitPower = player.pet.nPoint.limitPower;
        if (player.fusion.typeFusion != ConstPlayer.NON_FUSION) {
            player.pet.unFusion();
        }
        ChangeMapService.gI().exitMap(player.pet);
        player.pet.dispose();
        player.pet = null;
        createMabuPet(player, limitPower);
    }

    public void changeMabuPet(Player player, int gender) {
        byte limitPower = player.pet.nPoint.limitPower;
        if (player.fusion.typeFusion != ConstPlayer.NON_FUSION) {
            player.pet.unFusion();
        }
        ChangeMapService.gI().exitMap(player.pet);
        player.pet.dispose();
        player.pet = null;
        createMabuPet(player, gender, limitPower);
    }
        public void changeBlack(Player player, int gender) {
        byte limitPower = player.pet.nPoint.limitPower;
        if (player.fusion.typeFusion != ConstPlayer.NON_FUSION) {
            player.pet.unFusion();
        }
        ChangeMapService.gI().exitMap(player.pet);
        player.pet.dispose();
        player.pet = null;
        createBlack(player, gender, limitPower);
    }
    public void changeBlackGokuRose(Player player, int gender) {
        byte limitPower = player.pet.nPoint.limitPower;
        if (player.fusion.typeFusion != ConstPlayer.NON_FUSION) {
            player.pet.unFusion();
        }
        ChangeMapService.gI().exitMap(player.pet);
        player.pet.dispose();
        player.pet = null;
        createBlackGokuRose(player, gender, limitPower);
    }
    public void changeNamePet(Player player, String name) {
        try {
            if (!InventoryService.gI().isExistItemBag(player, 400)) {
                Service.gI().sendThongBao(player, "Bạn cần thẻ đặt tên đệ tử, mua tại Santa");
                return;
            } else if (Util.haveSpecialCharacter(name)) {
                Service.gI().sendThongBao(player, "Tên không được chứa ký tự đặc biệt");
                return;
            } else if (name.length() > 10) {
                Service.gI().sendThongBao(player, "Tên quá dài");
                return;
            }
            ChangeMapService.gI().exitMap(player.pet);
            player.pet.name = "$" + name.toLowerCase().trim();
            InventoryService.gI().subQuantityItemsBag(player, InventoryService.gI().findItemBag(player, 400), 1);
            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                    Service.gI().chatJustForMe(player, player.pet, "Cảm ơn sư phụ đã đặt cho con tên " + name);
                } catch (Exception e) {
                }
            }).start();
        } catch (Exception ex) {

        }
    }

    private int[] getDataPetNormal() {
        int[] petData = new int[5];
        petData[0] = Util.nextInt(40, 105) * 20; //hp
        petData[1] = Util.nextInt(40, 105) * 20; //mp
        petData[2] = Util.nextInt(20, 45); //dame
        petData[3] = Util.nextInt(9, 50); //def
        petData[4] = Util.nextInt(0, 2); //crit
        return petData;
    }

    private int[] getDataPetMabu() {
        int[] petData = new int[5];
        petData[0] = Util.nextInt(40, 105) * 20; //hp
        petData[1] = Util.nextInt(40, 105) * 20; //mp
        petData[2] = Util.nextInt(50, 120); //dame
        petData[3] = Util.nextInt(9, 50); //def
        petData[4] = Util.nextInt(0, 2); //crit
        return petData;
    }

    private int[] getDataBlack() {
        int[] petData = new int[5];
        petData[0] = Util.nextInt(40, 115) * 20; //hp
        petData[1] = Util.nextInt(40, 115) * 20; //mp
        petData[2] = Util.nextInt(70, 140); //dame
        petData[3] = Util.nextInt(9, 50); //def
        petData[4] = Util.nextInt(0, 2); //crit
        return petData;
    }

    private void createNewPet(Player player, boolean isMabu, boolean isBeerus, boolean isBlack, boolean isBlackGokuRose, byte... gender) {
        int[] data = isMabu ? getDataPetMabu()
                : (isBeerus || isBlack || isBlackGokuRose) ? getDataBlack()
                : getDataPetNormal();
        Pet pet = new Pet(player);
        pet.name = "$" + (isMabu ? "Mabư" : isBeerus ? "Beerus" : isBlack ? "Black Goku" : isBlackGokuRose ? "Black Goku Rose" : "Đệ tử");
        pet.gender = (gender != null && gender.length != 0) ? gender[0] : (byte) Util.nextInt(0, 2);
        pet.id = player.isPl() ? -player.id : -Math.abs(player.id) - 100000;
        pet.nPoint.power = isMabu || isBeerus || isBlack || isBlackGokuRose ? 1500000 : 2000;
        pet.typePet = (byte) (isMabu ? 1 : isBeerus ? 2 : isBlack ? 3 : isBlackGokuRose ? 4 : 0);
        pet.nPoint.stamina = 1000;
        pet.nPoint.maxStamina = 1000;
        pet.nPoint.hpg = data[0];
        pet.nPoint.mpg = data[1];
        pet.nPoint.dameg = data[2];
        pet.nPoint.defg = data[3];
        pet.nPoint.critg = data[4];
        for (int i = 0; i < 7; i++) {
            pet.inventory.itemsBody.add(ItemService.gI().createItemNull());
        }
        pet.playerSkill.skills.add(SkillUtil.createSkill(Util.nextInt(0, 2) * 2, 1));
        for (int i = 0; i < 6; i++) {
            pet.playerSkill.skills.add(SkillUtil.createEmptySkill());
        }
        pet.nPoint.calPoint();
        pet.nPoint.setFullHpMp();
        player.pet = pet;
    }

    public static void Pet2(Player pl, int h, int b, int l) {
        if (pl.newPet != null) {
            pl.newPet.dispose();
        }
        pl.newPet = new NewPet(pl, (short) h, (short) b, (short) l);
        pl.newPet.name = "$";
        pl.newPet.gender = pl.gender;
        pl.newPet.nPoint.tiemNang = 1;
        pl.newPet.nPoint.power = 1;
        pl.newPet.nPoint.limitPower = 1;
        pl.newPet.nPoint.hpg = 500000000;
        pl.newPet.nPoint.mpg = 500000000;
        pl.newPet.nPoint.hp = 500000000;
        pl.newPet.nPoint.mp = 500000000;
        pl.newPet.nPoint.dameg = 1;
        pl.newPet.nPoint.defg = 1;
        pl.newPet.nPoint.critg = 1;
        pl.newPet.nPoint.stamina = 1;
        pl.newPet.nPoint.setBasePoint();
        pl.newPet.nPoint.setFullHpMp();
    }
}
