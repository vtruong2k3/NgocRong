package player;
import consts.ConstAchievement;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import player.system.Template.AchievementQuest;
import player.system.Template.AchievementTemplate;
import server.Manager;

public class Achievement {

    private Player player;

    @Getter
    private List<AchievementQuest> achievementList;

    public Achievement(Player player) {
        this.player = player;
        this.achievementList = new ArrayList<>();
    }

    public synchronized void add(AchievementQuest achievement) {
        if (this.achievementList != null) {
            this.achievementList.add(achievement);
        }
    }

    public synchronized AchievementQuest get(int index) {
        return achievementList != null && index >= 0 && index < achievementList.size()
                ? achievementList.get(index) : null;
    }

    public synchronized long getCompleted(int index) {
        AchievementQuest aq = get(index);
        if (aq != null) {
            switch (index) {
                case 0, 1, 16 -> {
                    aq.completed = player.nPoint.power;
                }
                case 2 -> {
                    aq.completed = player.magicTree.level;
                }
                case ConstAchievement.HOAT_DONG_CHAM_CHI -> {
                    return aq.completed / (60 * 60 * 1000);
                }
            }
            return aq.completed;
        }
        return 0;
    }

    public synchronized boolean isFinish(int index, long maxCount) {
        AchievementQuest aq = get(index);
        return aq != null && (aq.isRecieve || getCompleted(index) >= maxCount);
    }

    public synchronized boolean isRecieve(int index) {
        AchievementQuest aq = get(index);
        return aq != null && aq.isRecieve;
    }

    public synchronized boolean canReward(int index) {
        if (achievementList == null || index < 0 || index >= Manager.ACHIEVEMENT_TEMPLATE.size()) {
            return false;
        }
        AchievementQuest aq = get(index);
        AchievementTemplate at = Manager.ACHIEVEMENT_TEMPLATE.get(index);
        return aq != null && at != null && !aq.isRecieve && getCompleted(index) >= at.maxCount;
    }

    public synchronized void done(int index, long completed) {
        AchievementQuest current = get(index);
        if (current != null) {
            achievementList.set(index, new AchievementQuest(current.completed + completed, current.isRecieve));
        }
    }

    public synchronized void doneNotAdd(int index, long completed) {
        AchievementQuest current = get(index);
        if (current != null) {
            achievementList.set(index, new AchievementQuest(completed, current.isRecieve));
        }
    }

    public synchronized void reward(int index) {
        AchievementQuest current = get(index);
        if (current != null) {
            achievementList.set(index, new AchievementQuest(current.completed, true));
        }
    }

    public synchronized void dispose() {
        if (achievementList != null) {
            achievementList.clear();
            achievementList = null;
        }
        player = null;
    }

}
