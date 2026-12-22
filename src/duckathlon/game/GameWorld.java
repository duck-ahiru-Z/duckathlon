package duckathlon.game;

import java.awt.Color;
import java.awt.Graphics2D;

public class GameWorld {

    private Duck duck;
    private Course course;

    private int groundY;
    private int cameraX;

    // ゲームの初期設定
    public GameWorld() {
        duck = new Duck(120, 400);
        course = new Course();
    }

    // ゲームの状態を更新する
    public void update(boolean left, boolean right,
                       boolean jump, int width, int height) {

        groundY = height - 85;

        duck.update(left, right, jump,
                    groundY, course, height);

        updateCamera(width);
    }

    // カメラの位置を更新する
    private void updateCamera(int width) {

        cameraX = (int) duck.getX() - width / 2;

        int maxCameraX = Math.max(0, course.getWidth() - width);

        if (cameraX < 0) {
            cameraX = 0;
        }

        if (cameraX > maxCameraX) {
            cameraX = maxCameraX;
        }
    }

    // ゲーム画面を描画する
    public void draw(Graphics2D g2, int width, int height) {

        // 空
        g2.setColor(new Color(190, 225, 245));
        g2.fillRect(0, 0, width, height);

        Graphics2D g = (Graphics2D) g2.create();

        g.translate(-cameraX, 0);

        // 雲
        g.setColor(Color.WHITE);

        for (int x = 100; x < course.getWidth(); x += 550) {
            g.fillOval(x, 70, 100, 35);
            g.fillOval(x + 30, 55, 70, 45);
        }

        // コース
        course.draw(g, groundY, height);

        // あひる
        duck.draw(g);

        g.dispose();

        // 操作説明
        g2.setColor(Color.BLACK);
        g2.drawString("A / D : Move", 20, 30);
        g2.drawString("W / SPACE : Jump", 20, 50);

        // 復活待ちの表示
        if (duck.isRespawning()) {
            g2.drawString("復活までお待ちください",
                          width / 2 - 65, height / 2);
        }
    }
}