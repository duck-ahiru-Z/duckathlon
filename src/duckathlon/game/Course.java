package duckathlon.game;

import java.awt.Color;
import java.awt.Graphics2D;

public class Course {

    // コース全体の長さ
    private static final int WIDTH = 3200;

    // 水上区間
    private static final int WATER_START = 800;
    private static final int WATER_END = 1500;

    // 穴の区間
    private static final int HOLE_START = 2100;
    private static final int HOLE_END = 2220;

    // コースの長さを取得する
    public int getWidth() {
        return WIDTH;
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

        drawGround(g, HOLE_END, WIDTH,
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
}