package duckathlon.game;

import java.awt.Color;
import java.awt.Graphics2D;

import duckathlon.common.GameConstants;

public class GameWorld {

    private Duck duck;

    // 他のプレイヤーのあひる
    private final Duck[] others = new Duck[GameConstants.MAX_PLAYERS + 1];

    private Course course;

    private int groundY;
    private int cameraX;

    // ゲームの初期設定
    public GameWorld() {

        course = new Course();

        resetRace();
    }

    // ゲームの状態を更新する
    public void update(boolean left, boolean right,
                    boolean jump, int width, int height) {

        groundY = height - 85;

        duck.update(left, right, jump,
                    groundY, course, height);

        // 障害物との衝突判定
        checkCollision();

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

        // 他のプレイヤーを描画する
        Graphics2D remote = (Graphics2D) g.create();

        // 地面を基準とした座標に変換する
        remote.translate(0, groundY);

        for (int i = 1; i < others.length; i++) {

            Duck other = others[i];

            if (other == null) {
                continue;
            }

            other.draw(remote);

            // プレイヤー番号を表示する
            remote.setColor(Color.BLACK);

            remote.drawString(
                i + "P",
                (int)other.getX(),
                (int)other.getY() - 8
            );
        }

        remote.dispose();

        // 自分のあひるを最後に描画する
        duck.draw(g);

        g.dispose();

        // HPゲージ
        drawHp(g2);

        // 操作説明
        g2.setColor(Color.BLACK);
        g2.drawString("A / D : Move", 20, 85);
        g2.drawString("W / SPACE : Jump", 20, 105);

        // 復活待ちの表示
        if (duck.isRespawning()) {

            g2.drawString("復活までお待ちください",
                        width / 2 - 65, height / 2);
        }
    }

    // 障害物との衝突判定
    private void checkCollision() {

        if (duck.isRespawning()) {
            return;
        }

        Obstacle[] obstacles = course.getObstacles();

        for (int i = 0; i < obstacles.length; i++) {

            Obstacle obstacle = obstacles[i];

            if (duck.getBounds().intersects(
                    obstacle.getBounds(groundY))) {

                duck.damage(obstacle.getDamage());
            }
        }
    }


    // HPゲージを描画する
    private void drawHp(Graphics2D g) {

        int x = 20;
        int y = 20;
        int width = 200;
        int height = 20;

        int hp = duck.getHp();
        int maxHp = duck.getMaxHp();

        // 残りHPに応じてゲージの長さを計算する
        int hpWidth = width * hp / maxHp;

        // 背景
        g.setColor(new Color(65, 65, 65));
        g.fillRect(x, y, width, height);

        // 残りHPによって色を変更する
        if (hp > 50) {
            g.setColor(new Color(85, 190, 85));
        } else if (hp > 20) {
            g.setColor(new Color(241, 139, 0));
        } else {
            g.setColor(new Color(220, 60, 60));
        }

        g.fillRect(x, y, hpWidth, height);

        // 枠線
        g.setColor(Color.BLACK);
        g.drawRect(x, y, width, height);

        // HPの数値
        g.drawString("HP " + hp + " / " + maxHp, x, y + 37);
    }


    // 自分の位置情報を通信メッセージに変換する
    public String moveMessage() {

        return "MOVE " + (int)duck.getX()
            + " " + ((int)duck.getY() - groundY);
    }

    // 他のプレイヤーの位置を更新する
    public void moveOther(int id, int x, int y) {

        // 初めて位置情報を受信した場合
        if (others[id] == null) {

            others[id] = new Duck(x, y);

        } else {

            // 既に存在する場合は座標のみ更新する
            others[id].setPosition(x, y);
        }
    }

    // 退出したプレイヤーを削除する
    public void removeOther(int id) {

        others[id] = null;
    }



    // レース開始前の状態に戻す
    public void resetRace() {

        duck = new Duck(Duck.START_X, 400);

        cameraX = 0;

        java.util.Arrays.fill(others, null);
    }


    // スタート地点からの進捗率を求める
    public int getProgress() {

        double distance = duck.getX() - Duck.START_X;

        int length = GameConstants.GOAL_X - Duck.START_X;

        int percent = (int)(distance * 100 / length);

        return Math.max(0, Math.min(100, percent));
    }
}
