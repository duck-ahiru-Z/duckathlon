package duckathlon.game;

import java.awt.Color;
import java.awt.Graphics2D;

public class GameWorld {

    // コース全体の長さ
    private static final int COURSE_WIDTH = 3200;

    private Duck duck;

    private int groundY;

    // カメラのX座標
    private int cameraX;

    // ゲームの初期設定
    public GameWorld() {
        duck = new Duck(120, 400);
    }

    // ゲームの状態を更新する
    public void update(boolean left, boolean right,
                       boolean jump, int width, int height) {

        // 地面の位置
        groundY = height - 85;

        // あひるの状態を更新する
        duck.update(left, right, jump, groundY, COURSE_WIDTH);

        // カメラの位置を更新する
        updateCamera(width);
    }

    // カメラの位置を計算する
    private void updateCamera(int width) {

        // あひるの位置にカメラを追従させる
        cameraX = (int) duck.getX() - width / 2;

        // コースの右端におけるカメラの最大座標
        int maxCameraX = Math.max(0, COURSE_WIDTH - width);

        // コース外を表示しないようにする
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

        // コース描画用のGraphics2Dを作成
        Graphics2D g = (Graphics2D) g2.create();

        // カメラの位置に合わせて描画座標をずらす
        g.translate(-cameraX, 0);

        // 雲
        g.setColor(Color.WHITE);

        for (int x = 100; x < COURSE_WIDTH; x += 550) {
            g.fillOval(x, 70, 100, 35);
            g.fillOval(x + 30, 55, 70, 45);
        }

        // 地面
        g.setColor(new Color(125, 175, 75));
        g.fillRect(0, groundY, COURSE_WIDTH, height - groundY);

        // 地面の上の草
        g.setColor(new Color(75, 145, 55));
        g.fillRect(0, groundY, COURSE_WIDTH, 12);

        // スクロール確認用の地面の目印
        g.setColor(new Color(100, 155, 60));

        for (int x = 0; x < COURSE_WIDTH; x += 150) {
            g.fillRect(x, groundY + 30, 30, 8);
        }

        // あひるを描画
        duck.draw(g);

        // コースの描画を終了する
        g.dispose();

        // 操作説明は画面に固定して表示する
        g2.setColor(Color.BLACK);
        g2.drawString("A / D : Move", 20, 30);
        g2.drawString("W / SPACE : Jump", 20, 50);
    }
}