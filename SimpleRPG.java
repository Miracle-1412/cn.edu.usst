package cn.edu.usst;


import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
public class SimpleRPG {
    public static void main(String[] args) {
        Game game = new Game();
        game.run();
    }
}
class Game {
    private Scanner scanner = new Scanner(System.in);
    private    RecordManager recordManager;
    public Game() {
               recordManager = new RecordManager();
                System.out.println("战绩文件: record.txt");
                System.out.println("当前战绩数量: " + recordManager.getRecordCount());
    }
    public void run() {
        System.out.println("=== 简单游戏 ===");
        while (true) {
            System.out.println("\n请选择场景：");
            System.out.println("1 - 练习场");
            System.out.println("2 - 竞技场");
            System.out.println("3 - 查看战绩");
            System.out.println("4 - 清空战绩");
            System.out.println("0 - 退出游戏");
            System.out.print("请输⼊选择：");
            int choice = scanner.nextInt();
            switch (choice) {
                case 1:
                    new TrainingScene().start();
                    break;
                case 2:
                    new BattleScene().start();
                    break;
                case 3:
                    new RecordManager().showRecords();
                case 4:
                    new RecordManager().clearRecords();
                case 0:
                    System.out.println("游戏结束，再⻅！");
                    return;
                default:
                    System.out.println("⽆效选择，请重新输⼊！");
            }
        }
    }
}

class Character {
    String name;
    int health;
    int maxHealth;
    int attack;
    boolean isAlive = true;
    public Character(String name, int maxHealth, int attack) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.attack = attack;
    }
    public void attack(Character target) {
        if (!isAlive || !target.isAlive) return;
        int damage = attack + (int)(Math.random() * 5);
        target.takeDamage(damage);
        System.out.println(name + " 攻击 " + target.name + "，造成 " + damage + " 点伤害");
    }
    public void takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            health = 0;
            isAlive = false;
            System.out.println(name + " 被击败了！");
        }
    }
    public void showStatus() {
        System.out.println(name + " - ⽣命值: " + health + "/" + maxHealth +
                (isAlive ? "" : " (死亡)"));
    }
}
abstract class Scene {
    public abstract void start();
}
class TrainingScene extends Scene {
    public void start() {
        System.out.println("\n=== 进⼊练习场 ===");
        RecordManager recordManager=new RecordManager();
        Character player = new Character("勇⼠", 100, 15);
        Character dummy = new Character("训练假⼈", 1000, 0);
        System.out.println("欢迎来到练习场！在这⾥你可以练习攻击。");
        int round = 1;
        int totalDamage=0;
        while (dummy.isAlive && round <= 5) {
            System.out.println("\n--- 第 " + round + " 轮 ---");
            int playerAttack = player.attack + (int)(Math.random() * 5);
            totalDamage += playerAttack;
            player.attack(dummy);
            dummy.showStatus();
            if (!dummy.isAlive) {
                System.out.println("\n训练假⼈被摧毁，重新⽣成...");
                dummy = new Character("训练假⼈", 1000, 0);
            }
            round++;
            try {
                Thread.sleep(1500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println("\n练习结束！");
        player.showStatus();
        String details="练习轮数："+(round-1)+",总伤害："+totalDamage;
        recordManager.saveRecord("练习场","完成",details);
    }
}
class BattleScene extends Scene {
    public void start() {
        System.out.println("\n=== 进⼊竞技场 ===");
        RecordManager recordManager=new RecordManager();
        Character player = new Character("英雄", 100, 20);
        String[] enemyNames = {"哥布林", "兽⼈", "骷髅兵", "狼⼈"};
        String enemyName = enemyNames[(int)(Math.random() * enemyNames.length)];
        int enemyHealth = 60 + (int)(Math.random() * 40);
        int enemyAttack = 10 + (int)(Math.random() * 10);
        Character enemy = new Character(enemyName, enemyHealth, enemyAttack);
        System.out.println("你遇到了 " + enemyName + "！");
        System.out.println("战⽃开始！\n");
        int round = 1;
        String result = "";
        int gold=0;
        boolean gotRareltem=false;
        while (player.isAlive && enemy.isAlive) {
            System.out.println("--- 第 " + round + " 回合 ---");
            player.attack(enemy);
            if (!enemy.isAlive) break;
            enemy.attack(player);
            if (!player.isAlive) break;
            player.showStatus();
            enemy.showStatus();
            round++;
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println("\n=== 战⽃结束 ===");
        if (player.isAlive) {
            System.out.println("恭喜！你获得了胜利！");
             gold = 20 + (int)(Math.random() * 30);
            System.out.println("获得 " + gold + " ⾦币");
            if (Math.random() < 0.2) {
                System.out.println("幸运！获得了稀有物品！");
            }
        } else {
            System.out.println("很遗憾，你被击败了...");
        }
        String details="敌人："+enemyName+",回合:"+round+",金币"+gold;
        recordManager.saveRecord("竞技场",result,details);
    }
}
class RecordManager {
    private static final String FILE_NAME = "record.txt";

    public void saveRecord(String scene, String result, String details) {
        try (FileWriter writer = new FileWriter(FILE_NAME, true)) {
            String time = new Date().toString();
            String record = time + " | " + scene + " | " + result + " | " + details + "\n";
            writer.write(record);
            System.out.println("战绩已保存");
        } catch (IOException e) {
            System.out.println("保存战绩失败");
        }
    }

    public void showRecords() {
        System.out.println("\n=== 游戏战绩 ===");
        try {
            File file = new File(FILE_NAME);
            if (!file.exists()) {
                System.out.println("暂无战绩记录");
                return;
            }
            try (Scanner fileScanner = new Scanner(file)) {
                int count = 1;
                while (fileScanner.hasNextLine()) {
                    String line = fileScanner.nextLine();
                    System.out.println(count + ". " + line);
                    count++;
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("暂无战绩记录");
        }
    }

    public void clearRecords() {
        try (FileWriter writer = new FileWriter(FILE_NAME)) {
            writer.write("");
            System.out.println("战绩已清空");
        } catch (IOException e) {
            System.out.println("清空战绩失败");
        }
    }

    public int getRecordCount() {
        try {
            File file = new File(FILE_NAME);
            if (!file.exists())
                return 0;
            int count = 0;
            try (Scanner scanner = new Scanner(file)) {
                while (scanner.hasNextLine()) {
                    scanner.nextLine();
                    count++;
                }
            }
            return count;
        } catch (FileNotFoundException e) {
            return 0;
        }
    }
}