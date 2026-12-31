package duckathlon.game;

import java.awt.Color;
import java.awt.Graphics2D;

import duckathlon.common.GameConstants;

public class Course {

    // 水上区間
    private static final int WATER_START = 800;
    private static final int WATER_END = 1500;

    // 穴の区間
    private static final int HOLE_START = 2100;
    private static final int HOLE_END = 2220;

    // コース上の障害物
    private Obstacle[] obstacles;

    // 障害物を配置する
    public Course() {

        obstacles = new Obstacle[] {
            new Obstacle(450, Obstacle.ROCK),
            new Obstacle(680, Obstacle.SPIKE),
            new Obstacle(1650, Obstacle.ROCK),
            new Obstacle(1880, Obstacle.SPIKE),
            new Obstacle(2450, Obstacle.ROCK),
            new Obstacle(2700, Obstacle.SPIKE),
            new Obstacle(2950, Obstacle.ROCK)
        };
    }

    // 障害物の一覧を取得する
    public Obstacle[] getObstacles() {
        return obstacles;
    }

    // コースの長さを取得する
    public int getWidth() {
        return GameConstants.COURSE_WIDTH;
    }

    // 水上にいるか判定する
    public boolean isWater(double x) {
        return x >= WATER_START && x < WATER_END;
    }

    // 穴の上にいるか判定する
    public boolean isHole(double x) {
        return x >= HOLE_START && x < HOLE_END;
    }

    // 穴に落ちた場合の復活地点
    public int getRespawnX() {
        return HOLE_START - 100;
    }

    // コースを描画する
    public void draw(Graphics2D g, int groundY, int height) {

        // 地上
        drawGround(g, 0, WATER_START, groundY, height);

        drawGround(g, WATER_END, HOLE_START,
                   groundY, height);

        drawGround(g, HOLE_END, GameConstants.COURSE_WIDTH,
                   groundY, height);

        // 水
        g.setColor(new Color(75, 175, 225));

        g.fillRect(WATER_START, groundY,
                   WATER_END - WATER_START,
                   height - groundY);

        // 水面
        g.setColor(new Color(145, 220, 250));

        g.fillRect(WATER_START, groundY,
                   WATER_END - WATER_START, 8);

        // 水面の模様
        g.setColor(Color.WHITE);

        for (int x = WATER_START + 20;
             x < WATER_END - 30; x += 80) {

            g.fillRect(x, groundY + 15, 25, 3);
        }

        // 障害物を描画する
        for (int i = 0; i < obstacles.length; i++) {

            obstacles[i].draw(g, groundY);
        }

        drawGoal(g, groundY);
    }

    // 指定した区間に地面を描画する
    private void drawGround(Graphics2D g,
                            int start, int end,
                            int groundY, int height) {

        int width = end - start;

        // 地面
        g.setColor(new Color(170, 120, 75));
        g.fillRect(start, groundY, width, height - groundY);

        // 草
        g.setColor(new Color(125, 190, 75));
        g.fillRect(start, groundY, width, 15);

        // 草の上部
        g.setColor(new Color(85, 155, 50));
        g.fillRect(start, groundY, width, 5);

        // 土の模様
        g.setColor(new Color(145, 100, 65));

        for (int x = start + 20; x < end - 30; x += 90) {
            g.fillRect(x, groundY + 35, 25, 8);
        }
    }


    // ゴールの旗を描画する
    private void drawGoal(Graphics2D g, int y) {

        int x = GameConstants.GOAL_X;

        // 旗の棒
        g.setColor(Color.BLACK);
        g.fillRect(x, y - 150, 4, 150);

        // チェッカーフラッグ
        for (int row = 0; row < 4; row++) {

            for (int col = 0; col < 6; col++) {

                g.setColor(
                    (row + col) % 2 == 0
                    ? Color.BLACK : Color.WHITE
                );

                g.fillRect(
                    x + 4 + col * 10,
                    y - 150 + row * 10,
                    10, 10
                );
            }
        }

        // ゴールライン
        g.setColor(Color.WHITE);
        g.fillRect(x, y, 4, 15);
    }
}
