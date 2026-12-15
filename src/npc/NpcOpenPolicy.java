package npc;

import consts.ConstNpc;

/** Distance enforcement policy for opening and confirming NPC interactions. */
public final class NpcOpenPolicy {

    public static final int MAX_INTERACTION_DISTANCE = 60;

    private NpcOpenPolicy() {
    }

    /** Returns true for map NPCs that trade, craft, consign, bank, or spend player assets. */
    public static boolean isTransactionNpc(int tempId) {
        return switch (tempId) {
            case ConstNpc.ONG_GOHAN,
                 ConstNpc.ONG_PARAGUS,
                 ConstNpc.ONG_MOORI,
                 ConstNpc.RUONG_DO,
                 ConstNpc.BUNMA,
                 ConstNpc.DENDE,
                 ConstNpc.APPULE,
                 ConstNpc.DR_DRIEF,
                 ConstNpc.CARGO,
                 ConstNpc.CUI,
                 ConstNpc.QUY_LAO_KAME,
                 ConstNpc.TRUONG_LAO_GURU,
                 ConstNpc.VUA_VEGETA,
                 ConstNpc.URON,
                 ConstNpc.BO_MONG,
                 ConstNpc.THUONG_DE,
                 ConstNpc.THAN_VU_TRU,
                 ConstNpc.BA_HAT_MIT,
                 ConstNpc.GHI_DANH,
                 ConstNpc.CUA_HANG_KY_GUI,
                 ConstNpc.BUNMA_TL,
                 ConstNpc.SANTA,
                 ConstNpc.QUOC_VUONG,
                 ConstNpc.QUA_TRUNG,
                 ConstNpc.BILL,
                 ConstNpc.WHIS -> true;
            default -> false;
        };
    }

    /** Returns true if a map NPC can be interacted with at the given distance. */
    public static boolean allowsDistance(int tempId, boolean isBlackBallWarMap, int distance) {
        if (tempId == ConstNpc.LY_TIEU_NUONG || tempId == ConstNpc.CALICK
                || tempId == ConstNpc.CON_MEO || tempId == ConstNpc.RONG_THIENG) {
            return true;
        }
        if (isBlackBallWarMap || isTransactionNpc(tempId)) {
            return distance >= 0 && distance <= MAX_INTERACTION_DISTANCE;
        }
        return true;
    }
}
